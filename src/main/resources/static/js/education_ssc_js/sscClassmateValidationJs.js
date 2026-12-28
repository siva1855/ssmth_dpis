/**
 * SSC Classmates Form – Field Input Restrictions & Validations
 * Location: /static/js/education_ssc_js/sscClassmateValidationJs.js
 */
(function () {
	'use strict';

	const REGEX_HALL_TICKET = /^[0-9]{6,10}$/;
	const REGEX_UPPER_SPACE_5_100 = /^[A-Z ]{5,100}$/;
	const REGEX_INDIAN_MOBILE = /^[6-9][0-9]{9}$/;
	const REGEX_UPPER_LETTERS_ONLY = /^[A-Z]+$/;
	const REGEX_ADDRESS = /^[A-Z0-9 .,-]{5,100}$/;

	const ALLOWED_GENDERS = ['MALE', 'FEMALE', 'OTHER'];
	const ALLOWED_IS_ALIVE = ['YES', 'NO'];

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

	/* Digits only with max length */
	function bindDigitsOnly(elId, maxLen) {
		const el = document.getElementById(elId);
		if (!el) return;
		el.addEventListener('input', function () {
			const cleaned = this.value.replace(/[^0-9]/g, '').slice(0, maxLen);
			if (this.value !== cleaned) {
				this.value = cleaned;
			}
		});
	}

	/* Indian mobile number: digits only, first digit must be 6-9, max 10 digits */
	function bindIndianMobile(elId) {
		const el = document.getElementById(elId);
		if (!el) return;
		el.addEventListener('input', function () {
			let cleaned = this.value.replace(/[^0-9]/g, '');
			while (cleaned.length > 0 && !/[6-9]/.test(cleaned.charAt(0))) {
				cleaned = cleaned.substring(1);
			}
			cleaned = cleaned.slice(0, 10);
			if (this.value !== cleaned) {
				this.value = cleaned;
			}
		});
	}

	/* Auto-uppercase & strip disallowed chars for uppercase letters + spaces only */
	function bindUpperSpaceOnly(elId) {
		const el = document.getElementById(elId);
		if (!el) return;
		el.addEventListener('input', function () {
			const cleaned = this.value.toUpperCase().replace(/[^A-Z ]/g, '').slice(0, 100);
			if (this.value !== cleaned) {
				this.value = cleaned;
			}
		});
	}

	/* Auto-uppercase & strip disallowed chars for Address: A-Z, 0-9, SPACE, ., -, , */
	function bindAddress(elId) {
		const el = document.getElementById(elId);
		if (!el) return;
		el.addEventListener('input', function () {
			const cleaned = this.value.toUpperCase().replace(/[^A-Z0-9 .,-]/g, '').slice(0, 100);
			if (this.value !== cleaned) {
				this.value = cleaned;
			}
		});
	}

	function getExistingClassmates() {
		const rows = document.querySelectorAll('#classmateListTable tbody tr[data-cm-id]');
		return Array.from(rows).map(function (row) {
			return {
				id: (row.getAttribute('data-cm-id') || '').trim(),
				name: (row.getAttribute('data-cm-name') || '').trim().toUpperCase(),
				mobile: (row.getAttribute('data-cm-mobile') || '').trim()
			};
		});
	}

	function isDuplicateNameAndMobile(name, mobile, editingId) {
		const existing = getExistingClassmates();
		const targetName = (name || '').trim().toUpperCase();
		const targetMobile = (mobile || '').trim();
		const currentId = (editingId || '').trim();

		return existing.some(function (item) {
			if (currentId && item.id === currentId) {
				return false;
			}
			return item.name === targetName && item.mobile === targetMobile;
		});
	}

	function validateClassmateForm(e) {
		const editingId = (document.getElementById('cmId')?.value || '').trim();

		// 1. Classmate Hall Ticket No (6 to 10 digits)
		const htNo = document.getElementById('cmHallTicketNo');
		if (htNo) {
			htNo.value = htNo.value.trim();
			if (!REGEX_HALL_TICKET.test(htNo.value)) {
				e.preventDefault();
				showError('Classmate Hall Ticket No must contain only numbers (6 to 10 digits).', htNo);
				return false;
			}
		}

		// 2. Name (uppercase letters and spaces only, 5-100)
		const nameEl = document.getElementById('cmName');
		let nameVal = '';
		if (nameEl) {
			nameEl.value = nameEl.value.trim().toUpperCase();
			nameVal = nameEl.value;
			if (!REGEX_UPPER_SPACE_5_100.test(nameVal)) {
				e.preventDefault();
				showError('Name must contain only uppercase letters and spaces (5 to 100 characters).', nameEl);
				return false;
			}
		}

		// 3. Mobile Number (10 digits starting with 6, 7, 8, or 9)
		const mobileEl = document.getElementById('cmMobile');
		let mobileVal = '';
		if (mobileEl) {
			mobileEl.value = mobileEl.value.trim();
			mobileVal = mobileEl.value;
			if (!REGEX_INDIAN_MOBILE.test(mobileVal)) {
				e.preventDefault();
				showError('Mobile Number must be a valid 10-digit Indian number starting with 6, 7, 8, or 9.', mobileEl);
				return false;
			}
		}

		// 4. Duplicate check for Name + Mobile Number combination
		if (nameVal && mobileVal && isDuplicateNameAndMobile(nameVal, mobileVal, editingId)) {
			e.preventDefault();
			showError("A classmate with Name '" + nameVal + "' and Mobile Number '" + mobileVal + "' already exists. Duplicate combination is not allowed.", mobileEl);
			return false;
		}

		// 5. Gender (uppercase letters only)
		const genderEl = document.getElementById('cmGender');
		if (genderEl) {
			const gVal = (genderEl.value || '').trim();
			if (!REGEX_UPPER_LETTERS_ONLY.test(gVal) || ALLOWED_GENDERS.indexOf(gVal) === -1) {
				e.preventDefault();
				showError('Please select a valid Gender (MALE, FEMALE, or OTHER).', genderEl);
				return false;
			}
		}

		// 6. Present Occupation (uppercase letters and spaces only, 5-100)
		const occEl = document.getElementById('cmPresentOccupation');
		if (occEl) {
			occEl.value = occEl.value.trim().toUpperCase();
			if (!REGEX_UPPER_SPACE_5_100.test(occEl.value)) {
				e.preventDefault();
				showError('Present Occupation must contain only uppercase letters and spaces (5 to 100 characters).', occEl);
				return false;
			}
		}

		// 7. Is Alive? (uppercase letters only)
		const aliveEl = document.getElementById('cmIsAlive');
		if (aliveEl) {
			const aVal = (aliveEl.value || '').trim();
			if (!REGEX_UPPER_LETTERS_ONLY.test(aVal) || ALLOWED_IS_ALIVE.indexOf(aVal) === -1) {
				e.preventDefault();
				showError('Please select a valid option for Is Alive? (YES or NO).', aliveEl);
				return false;
			}
		}

		// 8. Present Communication Address (A-Z, 0-9, SPACE, ., -, ,, 5-100)
		const addrEl = document.getElementById('cmPresentCommAdrs');
		if (addrEl) {
			addrEl.value = addrEl.value.trim().toUpperCase();
			if (!REGEX_ADDRESS.test(addrEl.value)) {
				e.preventDefault();
				showError('Present Communication Address must contain only uppercase letters, numbers, spaces, dots, hyphens, and commas (5 to 100 characters).', addrEl);
				return false;
			}
		}

		return true;
	}

	document.addEventListener('DOMContentLoaded', function () {
		const form = document.getElementById('classmateForm');
		if (!form) return;

		bindDigitsOnly('cmHallTicketNo', 10);
		bindUpperSpaceOnly('cmName');
		bindIndianMobile('cmMobile');
		bindUpperSpaceOnly('cmPresentOccupation');
		bindAddress('cmPresentCommAdrs');

		form.addEventListener('submit', validateClassmateForm);
	});
})();
