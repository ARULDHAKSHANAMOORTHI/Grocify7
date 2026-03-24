document.addEventListener('DOMContentLoaded', function () {

    /* ── Auto-fade alerts ── */
    document.querySelectorAll('.alert').forEach(function (alert) {
        setTimeout(function () { alert.style.opacity = '0'; }, 4000);
    });

    /* ── Password strength meter ── */
    var pwInput     = document.getElementById('password');
    var confirmInput = document.getElementById('confirmPassword');
    var strengthBar  = document.getElementById('strengthBar');
    var strengthLabel = document.getElementById('strengthLabel');
    var confirmHint  = document.getElementById('confirmHint');
    var submitBtn    = document.getElementById('submitBtn');

    var rules = {
        len:     { el: document.getElementById('rule-len'),     test: function (v) { return v.length >= 8; } },
        upper:   { el: document.getElementById('rule-upper'),   test: function (v) { return /[A-Z]/.test(v); } },
        lower:   { el: document.getElementById('rule-lower'),   test: function (v) { return /[a-z]/.test(v); } },
        digit:   { el: document.getElementById('rule-digit'),   test: function (v) { return /\d/.test(v); } },
        special: { el: document.getElementById('rule-special'), test: function (v) { return /[@#$%^&+=!*_\-]/.test(v); } }
    };

    function checkStrength(val) {
        var passed = 0;
        Object.keys(rules).forEach(function (key) {
            var ok = rules[key].test(val);
            if (rules[key].el) rules[key].el.classList.toggle('ok', ok);
            if (ok) passed++;
        });
        return passed;
    }

    function updateStrengthUI(val) {
        if (!strengthBar || !strengthLabel) return;
        var score = checkStrength(val);

        if (val.length === 0) {
            strengthBar.style.width = '0';
            strengthBar.style.background = '';
            strengthLabel.textContent = '';
            strengthLabel.className = 'strength-label';
            return;
        }

        var pct, color, text, cls;
        if (score <= 2) {
            pct = '33%'; color = '#e74c3c'; text = 'Weak'; cls = 'strength-weak';
        } else if (score <= 4) {
            pct = '66%'; color = '#f39c12'; text = 'Medium'; cls = 'strength-medium';
        } else {
            pct = '100%'; color = '#27ae60'; text = 'Strong ✓'; cls = 'strength-strong';
        }

        strengthBar.style.width = pct;
        strengthBar.style.background = color;
        strengthLabel.textContent = text;
        strengthLabel.className = 'strength-label ' + cls;
    }

    function updateConfirmUI() {
        if (!confirmInput || !confirmHint || !pwInput) return;
        var val = confirmInput.value;
        if (val.length === 0) {
            confirmHint.style.display = 'none';
            return;
        }
        confirmHint.style.display = 'block';
        if (val === pwInput.value) {
            confirmHint.textContent = '✓ Passwords match';
            confirmHint.className = 'confirm-hint confirm-match';
        } else {
            confirmHint.textContent = '✗ Passwords do not match';
            confirmHint.className = 'confirm-hint confirm-nomatch';
        }
    }

    if (pwInput) {
        pwInput.addEventListener('input', function () {
            updateStrengthUI(this.value);
            updateConfirmUI();
        });
    }

    if (confirmInput) {
        confirmInput.addEventListener('input', updateConfirmUI);
    }

    /* ── Phone: digits only, 10 chars ── */
    var phoneInput = document.getElementById('phone');
    var phoneHint  = document.getElementById('phoneHint');
    if (phoneInput) {
        phoneInput.addEventListener('input', function () {
            this.value = this.value.replace(/\D/g, '').slice(0, 10);
            if (!phoneHint) return;
            if (this.value.length > 0 && this.value.length < 10) {
                phoneHint.textContent = this.value.length + '/10 digits';
                phoneHint.style.color = '#f39c12';
                phoneHint.style.display = 'block';
            } else if (this.value.length === 10) {
                phoneHint.textContent = '✓ Valid phone number';
                phoneHint.style.color = '#27ae60';
                phoneHint.style.display = 'block';
            } else {
                phoneHint.style.display = 'none';
            }
        });
    }

    /* ── Form submit guard ── */
    var registerForm = document.getElementById('registerForm');
    if (registerForm) {
        registerForm.addEventListener('submit', function (e) {
            var pw  = pwInput  ? pwInput.value  : '';
            var cpw = confirmInput ? confirmInput.value : '';

            var allPassed = Object.keys(rules).every(function (key) { return rules[key].test(pw); });

            if (!allPassed) {
                e.preventDefault();
                alert('Password does not meet all requirements. Please check the rules below the password field.');
                if (pwInput) pwInput.focus();
                return;
            }

            if (pw !== cpw) {
                e.preventDefault();
                alert('Passwords do not match. Please re-enter your confirm password.');
                if (confirmInput) confirmInput.focus();
            }
        });
    }
});

/* ── Show/hide password eye toggle ── */
function toggleEye(inputId, eyeId) {
    var input = document.getElementById(inputId);
    if (!input) return;
    input.type = input.type === 'password' ? 'text' : 'password';
}
