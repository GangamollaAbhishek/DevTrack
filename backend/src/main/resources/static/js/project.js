/* Project module script. Loaded only on the project form page. */
(function () {
    'use strict';

    /** Key box: uppercase as the person types, and stop suggesting once they type their own. */
    function initProjectKey(keyInput) {
        keyInput.addEventListener('input', function () {
            keyInput.value = keyInput.value.toUpperCase();
            keyInput.dataset.dtTouched = 'true';
        });
    }

    /** Suggest a key from the first letters of the name while the key box is empty and untouched. */
    function initKeySuggestion(nameInput, keyInput) {
        nameInput.addEventListener('input', function () {
            if (keyInput.readOnly || keyInput.dataset.dtTouched === 'true') {
                return;
            }
            var letters = nameInput.value
                .split(/\s+/)
                .filter(function (word) { return word.length > 0; })
                .map(function (word) { return word.charAt(0); })
                .join('')
                .toUpperCase()
                .replace(/[^A-Z]/g, '')
                .substring(0, 10);
            keyInput.value = letters;
        });
    }

    /** Disable the Save button after the first click to prevent double posts. */
    function initSubmitGuard(form) {
        form.addEventListener('submit', function () {
            var button = form.querySelector('button[type="submit"]');
            if (button) {
                button.disabled = true;
            }
        });
    }

    document.addEventListener('DOMContentLoaded', function () {
        var form = document.querySelector('[data-dt-project-form]');
        if (!form) {
            return;
        }
        var keyInput = form.querySelector('[data-dt-project-key]');
        var nameInput = form.querySelector('[data-dt-project-name]');

        if (keyInput && !keyInput.readOnly) {
            initProjectKey(keyInput);
            if (nameInput && keyInput.value === '') {
                initKeySuggestion(nameInput, keyInput);
            }
        }
        initSubmitGuard(form);
    });
}());
