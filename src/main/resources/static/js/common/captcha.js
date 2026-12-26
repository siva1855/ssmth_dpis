let generatedCaptcha = "";

function generateCaptcha() {
    let digits = "0123456789";
    generatedCaptcha = "";

    for (let i = 0; i < 6; i++) {
        generatedCaptcha += digits.charAt(Math.floor(Math.random() * digits.length));
    }

    document.getElementById("captcha").innerText = generatedCaptcha;
}



// Generate on page load
window.onload = generateCaptcha;
