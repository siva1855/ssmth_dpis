/**
 * SSC Upload Photos Form – Field Input Restrictions & Validations
 * Location: /static/js/education_ssc_js/sscPhotoValidationJs.js
 */
(function () {
	'use strict';

	const MIN_FILE_SIZE_BYTES = 5 * 1024; // 5 KB
	const MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5 MB
	const REGEX_PHOTO_TITLE = /^[A-Z0-9 ]{5,100}$/;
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

	function bindPhotoTitle(elId) {
		const el = document.getElementById(elId);
		if (!el) return;
		el.addEventListener('input', function () {
			const cleaned = this.value.toUpperCase().replace(/[^A-Z0-9 ]/g, '').slice(0, 100);
			if (this.value !== cleaned) {
				this.value = cleaned;
			}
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
			return isRequired ? 'Please upload a photo file.' : null;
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

	function handlePhotoFileChange() {
		const fileInput = document.getElementById('photoFile');
		if (!fileInput || !fileInput.files || fileInput.files.length === 0) return;

		const file = fileInput.files[0];
		const error = validateFileObject(file, true);
		if (error) {
			fileInput.value = '';
			showError(error, fileInput);
		}
	}

	function getExistingPhotos() {
		const rows = document.querySelectorAll('#photoListTable tbody tr[data-photo-id]');
		return Array.from(rows).map(function (row) {
			return {
				id: (row.getAttribute('data-photo-id') || '').trim(),
				title: (row.getAttribute('data-photo-title') || '').trim().toUpperCase()
			};
		});
	}

	function isDuplicateTitle(title, editingId) {
		const existing = getExistingPhotos();
		const targetTitle = (title || '').trim().toUpperCase();
		const currentId = (editingId || '').trim();

		return existing.some(function (item) {
			if (currentId && item.id === currentId) {
				return false;
			}
			return item.title === targetTitle;
		});
	}

	function validatePhotoForm(e) {
		const titleEl = document.getElementById('photoTitle');
		const fileInput = document.getElementById('photoFile');
		const editingPhotoId = (document.getElementById('photoId')?.value || '').trim();
		const isNew = !editingPhotoId;

		// 1. Photo Title (A-Z, 0-9, SPACE, 5 to 100 & unique)
		if (titleEl) {
			titleEl.value = titleEl.value.trim().toUpperCase();
			if (!REGEX_PHOTO_TITLE.test(titleEl.value)) {
				e.preventDefault();
				showError('Photo Title must contain only uppercase letters (A-Z), numbers (0-9), and spaces (5 to 100 characters).', titleEl);
				return false;
			}
			if (isDuplicateTitle(titleEl.value, editingPhotoId)) {
				e.preventDefault();
				showError("Photo Title '" + titleEl.value + "' already exists. Duplicate Photo Title is not allowed.", titleEl);
				return false;
			}
		}

		// 2. Upload Photo file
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
		const form = document.getElementById('photoForm');
		if (!form) return;

		bindPhotoTitle('photoTitle');

		const fileInput = document.getElementById('photoFile');
		if (fileInput) {
			fileInput.addEventListener('change', handlePhotoFileChange);
		}

		form.addEventListener('submit', validatePhotoForm);
	});
})();
