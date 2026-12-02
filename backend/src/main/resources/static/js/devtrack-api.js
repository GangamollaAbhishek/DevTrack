window.DevTrackApi = (function () {
    'use strict';

    function showAlert(alertBox, type, text) {
        if (!alertBox) {
            return;
        }
        alertBox.className = 'alert alert-' + type;
        alertBox.textContent = text;
    }

    function csrfHeaders() {
        var headers = {
            'Content-Type': 'application/json',
            'Accept': 'application/json'
        };
        var tokenMeta = document.querySelector('meta[name=_csrf]');
        var headerMeta = document.querySelector('meta[name=_csrf_header]');
        if (tokenMeta && headerMeta) {
            headers[headerMeta.content] = tokenMeta.content;
        }
        return headers;
    }

    function request(method, url, payload) {
        return fetch(url, {
            method: method,
            headers: csrfHeaders(),
            credentials: 'same-origin',
            body: payload ? JSON.stringify(payload) : undefined
        }).then(function (response) {
            return response.json().catch(function () {
                return {
                    success: false,
                    error: { message: 'Unexpected response (' + response.status + ')' }
                };
            });
        });
    }

    return {
        showAlert: showAlert,
        csrfHeaders: csrfHeaders,
        request: request
    };
})();

