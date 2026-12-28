/**
 * SSC Certificates Upload Form – Field Validations
 * Location: /static/js/education_ssc_js/sscCertificateValidationJs.js
 */
(function () {
	'use strict';

	const MIN_FILE_SIZE_BYTES = 5 * 1024; // 5 KB
	const MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5 MB
	const ALLOWED_EXTENSIONS = ['jpg', 'jpeg', 'png', 'pdf'];
	const ALLOWED_MIME_TYPES = ['image/jpeg', 'image/png', 'application/pdf'];

	function showError(message, focusEl) {
		if (typeof Swal !== 'undefined' && Swal.fire) {
			Swal.fire({
				icon: 'warning',
				title: 'Validation Error',
				text: message,
				confirmButtonColor: '#1a4d8f'
			}).then(function () {
				if (focusEl) focusEl.focus();
			});
		} else {
			alert(message);
			if (focusEl) focusEl.focus();
		}
	}

	function getExistingCertificates() {
		const rows = document.querySelectorAll('#certListTable tbody tr[data-cert-id]');
		return Array.from(rows).map(function (row) {
			return {
				id: (row.getAttribute('data-cert-id') || '').trim(),
				typeId: (row.getAttribute('data-cert-type-id') || '').trim(),
				typeName: (row.getAttribute('data-cert-type-name') || '').trim().toLowerCase()
			};
		});
	}

	function isDuplicateCertificateType(selectedTypeId, selectedTypeName, editingCertId) {
		const existing = getExistingCertificates();
		const targetId = (selectedTypeId || '').trim();
		const targetName = (selectedTypeName || '').trim().toLowerCase();
		const currentId = (editingCertId || '').trim();

		return existing.some(function (item) {
			if (currentId && item.id === currentId) {
				return false;
			}
			if (targetId && item.typeId && item.typeId === targetId) {
				return true;
			}
			if (targetName && item.typeName && item.typeName === targetName) {
				return true;
			}
			return false;
		});
	}

	function getFileExtension(fileName) {
		if (!fileName || fileName.indexOf('.') === -1) {
			return '';
		}
		return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
	}

	function validateFileObject(file, isRequired) {
		if (!file) {
			return isRequired ? 'Please upload a certificate file.' : null;
		}

		if (file.size === 0) {
			return 'Zero KB (empty) file is not allowed. Please upload a valid file between 5 KB and 5 MB.';
		}

		if (file.size < MIN_FILE_SIZE_BYTES) {
			return 'File size must be at least 5 KB.';
		}

		if (file.size > MAX_FILE_SIZE_BYTES) {
			return 'File size must not exceed 5 MB.';
		}

		const ext = getFileExtension(file.name);
		if (!ext || ALLOWED_EXTENSIONS.indexOf(ext) === -1) {
			return "Invalid file format '." + (ext || 'unknown') + "'. Allowed formats: jpg, jpeg, png, pdf.";
		}

		if (file.type && ALLOWED_MIME_TYPES.indexOf(file.type.toLowerCase()) === -1) {
			return "Invalid file content type '" + file.type + "'. Allowed formats: jpg, jpeg, png, pdf.";
		}

		return null;
	}

	window.updateCertificateOptions = function () {
		const sel = document.getElementById('certTypeSelect');
		if (!sel) return;

		const editingCertId = (document.getElementById('certId')?.value || '').trim();
		const currentVal = sel.value;

		Array.from(sel.options).forEach(function (opt) {
			if (!opt.value) {
				opt.disabled = false;
				return;
			}
			const isDup = isDuplicateCertificateType(opt.value, opt.textContent, editingCertId);
			opt.disabled = isDup && opt.value !== currentVal;
		});
	};

	function handleCertTypeChange() {
		const sel = document.getElementById('certTypeSelect');
		if (!sel || !sel.value) return;

		const editingCertId = (document.getElementById('certId')?.value || '').trim();
		const selectedOption = sel.options[sel.selectedIndex];
		const selectedName = selectedOption ? selectedOption.textContent : '';

		if (isDuplicateCertificateType(sel.value, selectedName, editingCertId)) {
			showError("Certificate Type '" + selectedName.trim() + "' is already uploaded. Duplicate Certificate Type is not allowed.", sel);
			sel.value = '';
		}
		window.updateCertificateOptions();
	}

	function handleCertFileChange() {
		const fileInput = document.getElementById('certFile');
		if (!fileInput || !fileInput.files || fileInput.files.length === 0) return;

		const file = fileInput.files[0];
		const error = validateFileObject(file, true);
		if (error) {
			fileInput.value = '';
			showError(error, fileInput);
		}
	}

	function validateCertForm(e) {
		const sel = document.getElementById('certTypeSelect');
		const fileInput = document.getElementById('certFile');
		const editingCertId = (document.getElementById('certId')?.value || '').trim();
		const isNew = !editingCertId;

		// 1. Validate Certificate Type (required & no duplicate)
		if (sel) {
			if (!sel.value) {
				e.preventDefault();
				showError('Please select a Certificate Type.', sel);
				return false;
			}
			const selectedOption = sel.options[sel.selectedIndex];
			const selectedName = selectedOption ? selectedOption.textContent : '';
			if (isDuplicateCertificateType(sel.value, selectedName, editingCertId)) {
				e.preventDefault();
				showError("Certificate Type '" + selectedName.trim() + "' is already uploaded. Duplicate Certificate Type is not allowed.", sel);
				return false;
			}
		}

		// 2. Validate Upload Certificate file
		if (fileInput) {
			const file = (fileInput.files && fileInput.files.length > 0) ? fileInput.files[0] : null;
			const fileError = validateFileObject(file, isNew);
			if (fileError) {
				e.preventDefault();
				if (file) {
					fileInput.value = '';
				}
				showError(fileError, fileInput);
				return false;
			}
		}

		return true;
	}

	document.addEventListener('DOMContentLoaded', function () {
		const form = document.getElementById('certForm');
		if (!form) return;

		const sel = document.getElementById('certTypeSelect');
		const fileInput = document.getElementById('certFile');

		if (sel) {
			sel.addEventListener('change', handleCertTypeChange);
		}
		if (fileInput) {
			fileInput.addEventListener('change', handleCertFileChange);
		}

		form.addEventListener('submit', validateCertForm);
		window.updateCertificateOptions();
	});
})();
