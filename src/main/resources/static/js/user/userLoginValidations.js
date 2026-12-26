// Validate Captcha
function validateCaptcha() {
    let entered = document.getElementById("cpatchaTextBox").value;
    if (entered !== generatedCaptcha) {
        document.getElementById("invalidCaptcha").innerText = "Invalid Captcha";
        return false;
    }
    return true;
}


function togglePassword() {
    const passwordInput = document.getElementById("passwordField");
    const toggleIcon = document.getElementById("passwordToggleIcon");

    // Check current visibility
    const isHidden = passwordInput.type === "password";

    if (isHidden) {
        passwordInput.type = "text"; // Show password
		toggleIcon.classList.remove("fa-eye-slash");
		        toggleIcon.classList.add("fa-eye");
        console.log("Password visible:", passwordInput.value);
    } else {
        passwordInput.type = "password"; // Hide password
        
		
		toggleIcon.classList.remove("fa-eye");
		       toggleIcon.classList.add("fa-eye-slash");
        console.log("Password hidden:", passwordInput.value);
    }
}


/* ==========================================
   Username Character Restriction
========================================== */

/* Allow only lowercase letters, numbers and underscore */
function allowUsernameChars(event) {
    const char = String.fromCharCode(event.which);

    const regex = /^[a-z0-9_]$/;
    if (!regex.test(char)) {
        event.preventDefault();
        return false;
    }
    return true;
}

/* Enforce rules dynamically */
function sanitizeUsername(input) {

    // Remove invalid characters
    input.value = input.value.replace(/[^a-z0-9_]/g, '');

    // Remove starting numbers or underscore
    input.value = input.value.replace(/^[0-9_]+/, '');

    // Enforce max length 15
    if (input.value.length > 15) {
        input.value = input.value.substring(0, 15);
    }
}


/* ==========================================
   Password Character Restriction
========================================== */

/* Allow only valid password characters */
function allowPasswordChars(event) {
    const char = String.fromCharCode(event.which);
    const regex = /^[a-zA-Z0-9_\-@#$!]$/;

    if (!regex.test(char)) {
        event.preventDefault();
        return false;
    }
    return true;
}

/* Enforce max length and remove invalid chars */
function sanitizePassword(input) {

    // Remove invalid characters
    input.value = input.value.replace(/[^a-zA-Z0-9_\-@#$!]/g, '');

    // Enforce max length 10
    if (input.value.length > 10) {
        input.value = input.value.substring(0, 10);
    }
}


/* ==========================================
   Repeated Character Check (3 max)
========================================== */
function hasMoreThanThreeSameChars(value) {
    // Matches any character repeated 4 times consecutively
    return /(.)\1\1\1/.test(value);
}


/* ==========================================
   FORM VALIDATION (FINAL)
========================================== */

function validateLoginForm() {

    const username = document.getElementById("usernameField").value.trim();
    const password = document.getElementById("passwordField").value.trim();
    const captchaInput = document.getElementById("cpatchaTextBox").value.trim();
    const captchaGenerated = document.getElementById("captcha").innerText.trim();

    /* ---------- USERNAME ---------- */
    if (username === "") {
        showAlert("", "User Name is required","usernameField");
        return false;
    }

    if (username.length < 4 || username.length > 15) {
        showAlert("Validation Error", "User Name must be 4 to 15 characters","usernameField");
        return false;
    }

    // Must start with lowercase letter, allow a-z 0-9 _
    const usernameRegex = /^[a-z][a-z0-9_]{3,14}$/;

    if (!usernameRegex.test(username)) {
        showAlert(
            "Invalid User Name",
            "Username must start with a lowercase letter and contain only lowercase letters, numbers, and underscore (_)","usernameField"
        );
        return false;
    }
	
	/* ---------- USERNAME ---------- */
	if (hasMoreThanThreeSameChars(username)) {
	    showAlert("Invalid User Name",
	        "User Name must not contain the same character more than 3 times consecutively","usernameField"
	    );
	    return false;
	}

    /* ---------- PASSWORD ---------- */
    if (password === "") {
        showAlert("", "Password is required","passwordField");
        return false;
    }

    if (password.length < 4 || password.length > 10) {
        showAlert("Validation Error", "Password must be 4 to 10 characters","passwordField");
        return false;
    }

    const passwordRegex = /^[a-zA-Z0-9_\-@#$!]{4,10}$/;

    if (!passwordRegex.test(password)) {
        showAlert(
            "Invalid Password",
            "Password may contain A–Z, a–z, 0–9 and _ - @ # $ ! only","passwordField"
        );
        return false;
    }
	
	/* ---------- PASSWORD ---------- */
	if (hasMoreThanThreeSameChars(password.toLowerCase())) {
	    showAlert(
	        "Invalid Password",
	        "Password must not contain the same character more than 3 times consecutively","passwordField"
	    );
	    return false;
	}


    /* ---------- CAPTCHA ---------- */
    if (captchaInput === "") {
        showAlert("", "please enter captcha","cpatchaTextBox");
        return false;
    }

    if (captchaInput !== captchaGenerated) {
		showAlert("Invalid Captcha", "Captcha does not match", "cpatchaTextBox");
		document.getElementById("cpatchaTextBox").value = "";
		generateCaptcha();
		return false;
    }

    /* ---------- SUCCESS ---------- */
    Swal.fire({
        title: "Authenticating...",
        text: "Please wait",
        allowOutsideClick: false,
        didOpen: () => {
            Swal.showLoading();
        }
    });

    return true; // allow form submit
}

/* ==========================================
   SweetAlert Helper with Focus
========================================== */
function showAlert(title, message, fieldId) {
    Swal.fire({
		
        icon: "warning",
        title: title,
        text: message,
		showConfirmButton: true,
     	
    }).then(() => {
        if (fieldId) {
            const field = document.getElementById(fieldId);
            if (field) {
                field.focus();
                field.select(); // optional but user-friendly
            }
        }
    });
}

