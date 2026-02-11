var app = (function () {

    class Point {
        constructor(x, y) {
            this.x = x;
            this.y = y;
        }
    }

    var stompClient = null;
    var currentDrawingId = null;

    var renderPoint = function (point) {
        var canvas = document.getElementById("canvas");
        var ctx = canvas.getContext("2d");
        ctx.fillStyle = "#3498db";
        ctx.beginPath();
        ctx.arc(point.x, point.y, 3, 0, 2 * Math.PI);
        ctx.fill();
    };

    var renderPolygon = function (points) {
        if (points.length < 3) return;

        var canvas = document.getElementById("canvas");
        var ctx = canvas.getContext("2d");

        ctx.fillStyle = "rgba(46, 204, 113, 0.3)";
        ctx.strokeStyle = "#27ae60";
        ctx.lineWidth = 2;

        ctx.beginPath();
        ctx.moveTo(points[0].x, points[0].y);

        for (var i = 1; i < points.length; i++) {
            ctx.lineTo(points[i].x, points[i].y);
        }

        ctx.closePath();
        ctx.fill();
        ctx.stroke();

        console.log("Polígono dibujado con " + points.length + " puntos");
    };

    var getCanvasMousePosition = function (event) {
        var canvas = document.getElementById("canvas");
        var rect = canvas.getBoundingClientRect();
        return {
            x: Math.round(event.clientX - rect.left),
            y: Math.round(event.clientY - rect.top)
        };
    };

    var connectAndSubscribe = function () {
        console.info('Estableciendo conexión WebSocket...');

        var drawingIdInput = document.getElementById("drawingId");
        if (!drawingIdInput || !drawingIdInput.value) {
            alert('Por favor ingrese un identificador de dibujo');
            return;
        }

        currentDrawingId = drawingIdInput.value;
        var socket = new SockJS('/stompendpoint');
        stompClient = Stomp.over(socket);

        stompClient.connect({}, function (frame) {
            console.log('Conectado exitosamente: ' + frame);

            // Suscribirse al tópico de puntos
            stompClient.subscribe('/topic/newpoint.' + currentDrawingId, function (eventBody) {
                var receivedPoint = JSON.parse(eventBody.body);
                console.log('Punto recibido:', receivedPoint);
                renderPoint(receivedPoint);
            });

            // Suscribirse al tópico de polígonos
            stompClient.subscribe('/topic/newpolygon.' + currentDrawingId, function (eventBody) {
                var receivedPolygon = JSON.parse(eventBody.body);
                console.log('Polígono recibido:', receivedPolygon);
                renderPolygon(receivedPolygon);
            });

            // Actualizar UI
            document.getElementById("connectionStatus").textContent = "Conectado al dibujo: " + currentDrawingId;
            document.getElementById("connectionStatus").style.color = "#27ae60";
        }, function (error) {
            console.error('Error de conexión:', error);
            alert('Error al conectar con el servidor WebSocket');
        });
    };

    var clearCanvas = function() {
        var canvas = document.getElementById("canvas");
        var ctx = canvas.getContext("2d");
        ctx.clearRect(0, 0, canvas.width, canvas.height);
    };

    return {

        init: function () {
            console.log('Inicializando aplicación...');
            var canvas = document.getElementById("canvas");

            // Evento de clic en el canvas para dibujar puntos
            canvas.addEventListener('click', function (event) {
                if (!stompClient || !stompClient.connected) {
                    alert('Debe conectarse primero');
                    return;
                }

                var position = getCanvasMousePosition(event);
                app.publishPoint(position.x, position.y);
            });

            // Botón de conexión
            var btnConnect = document.getElementById("btnConnect");
            if (btnConnect) {
                btnConnect.addEventListener('click', function () {
                    clearCanvas();
                    connectAndSubscribe();
                });
            }
        },

        publishPoint: function (px, py) {
            if (!stompClient || !stompClient.connected) {
                alert('No hay conexión WebSocket activa');
                return;
            }

            var x = parseInt(px);
            var y = parseInt(py);

            if (isNaN(x) || isNaN(y)) {
                console.error('Coordenadas inválidas');
                return;
            }

            var point = new Point(x, y);
            console.info("Publicando punto: (" + x + ", " + y + ")");

            // Publicar en el endpoint del servidor (Parte IV)
            stompClient.send("/app/newpoint." + currentDrawingId, {}, JSON.stringify(point));
        },

        disconnect: function () {
            if (stompClient !== null) {
                stompClient.disconnect();
                console.log("Desconectado");
            }
            document.getElementById("connectionStatus").textContent = "Desconectado";
            document.getElementById("connectionStatus").style.color = "#e74c3c";
        }
    };

})();