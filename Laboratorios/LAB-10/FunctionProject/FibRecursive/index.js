var bigInt = require("big-integer");

// Memo global (persiste mientras la instancia está activa)
let memo = {};

module.exports = async function (context, req) {
    context.log('Recursive Fibonacci with memoization triggered.');

    let nth = req.body.nth;

    if (nth === undefined || nth === null) {
        context.res = {
            status: 400,
            body: "Please provide 'nth' parameter in the request body"
        };
        return;
    }

    if (nth < 0) {
        throw 'must be greater than 0';
    }

    try {
        let answer = fibMemo(nth);
        context.res = {
            body: answer.toString()
        };
    } catch (error) {
        context.res = {
            status: 500,
            body: "Error calculating Fibonacci: " + error
        };
    }
};

function fibMemo(n) {
    if (n in memo) {
        return memo[n];
    }

    let result;
    if (n === 0) {
        result = bigInt.zero;
    } else if (n === 1) {
        result = bigInt.one;
    } else {
        result = fibMemo(n - 1).add(fibMemo(n - 2));
    }

    memo[n] = result;
    return result;
}
