function onkeyupFieldNumericOnly(input) {
	input.value = input.value.replace(/[^0-9]/g, '');
}

function onkeyupFieldAlphabetsOnly(input) {
    input.value = input.value.replace(/[^A-Za-z]/g, '');
}

function onkeyupFieldUppercaseOnly(input) {
    input.value = input.value.toUpperCase().replace(/[^A-Z]/g, '');
}

function onkeyupFieldLowercaseOnly(input) {
    input.value = input.value.toLowerCase().replace(/[^a-z]/g, '');
}


function onkeyupFieldUppercaseAlphaNumeric(input) {
    input.value = input.value.toUpperCase().replace(/[^A-Z0-9]/g, '');
}


function onkeyupFieldLowercaseAlphaNumeric(input) {
    input.value = input.value.toLowerCase().replace(/[^a-z0-9]/g, '');
}

function onkeyupFieldAlphaNumeric(input) {
    input.value = input.value.replace(/[^a-zA-Z0-9]/g, '');
}

function onkeyupFieldLowercaseAlphaNumericUnderscore(input) {
    input.value = input.value.toLowerCase().replace(/[^a-z0-9_]/g, '');
}