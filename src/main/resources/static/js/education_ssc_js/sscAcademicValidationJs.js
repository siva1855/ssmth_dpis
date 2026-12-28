/**
 * SSC Academic Details Form – Field Input Restrictions & Validations
 * Location: /static/js/education_ssc_js/sscAcademicValidation.js
 */
(function () {
	'use strict';

	const MIN_YEAR = 1947;
	const MONTHS = [
		'January', 'February', 'March', 'April', 'May', 'June',
		'July', 'August', 'September', 'October', 'November', 'December'
	];

	const REGEX_UPPER_SPACE_5_100 = /^[A-Z ]{5,100}$/;
	const REGEX_UPPER_SPACE_DOT_COMMA_5_100 = /^[A-Z .,]{5,100}$/;
	const REGEX_SCHOOL_ADDRESS = /^[A-Z0-9 .,-]{5,100}$/;
	const REGEX_HALL_TICKET = /^[0-9]{6,10}$/;
	const REGEX_MARKS_3_DIGIT = /^[1-9][0-9]{2}$/;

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

	function parseISO(str) {
		if (!str || !/^\d{4}-\d{2}-\d{2}$/.test(str)) return null;
		const p = str.split('-').map(Number);
		const d = new Date(p[0], p[1] - 1, p[2]);
		if (d.getFullYear() !== p[0] || d.getMonth() !== p[1] - 1 || d.getDate() !== p[2]) return null;
		return d;
	}

	/* Auto-uppercase & strip disallowed chars for letters + spaces only */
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

	/* Auto-uppercase & strip disallowed chars for letters + spaces + dots + commas only */
	function bindUpperSpaceDotCommaOnly(elId) {
		const el = document.getElementById(elId);
		if (!el) return;
		el.addEventListener('input', function () {
			const cleaned = this.value.toUpperCase().replace(/[^A-Z .,]/g, '').slice(0, 100);
			if (this.value !== cleaned) {
				this.value = cleaned;
			}
		});
	}

	/* Auto-uppercase & strip disallowed chars for School Address: A-Z, 0-9, space, ., ,, - */
	function bindSchoolAddress(elId) {
		const el = document.getElementById(elId);
		if (!el) return;
		el.addEventListener('input', function () {
			const cleaned = this.value.toUpperCase().replace(/[^A-Z0-9 .,-]/g, '').slice(0, 100);
			if (this.value !== cleaned) {
				this.value = cleaned;
			}
		});
	}

	/* Digits only with max length */
	function bindDigitsOnly(elId, maxLen, disallowLeadingZero) {
		const el = document.getElementById(elId);
		if (!el) return;
		el.addEventListener('input', function () {
			let cleaned = this.value.replace(/[^0-9]/g, '');
			if (disallowLeadingZero) {
				cleaned = cleaned.replace(/^0+/, '');
			}
			cleaned = cleaned.slice(0, maxLen);
			if (this.value !== cleaned) {
				this.value = cleaned;
			}
		});
	}

	function validateForm(e) {
		const now = new Date();
		const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
		const minDate = new Date(MIN_YEAR, 0, 1);

		// 1. Candidate Name
		const candName = document.getElementById('candidateName');
		if (candName) {
			candName.value = candName.value.trim().toUpperCase();
			if (!REGEX_UPPER_SPACE_5_100.test(candName.value)) {
				e.preventDefault();
				showError('Candidate Name must contain only uppercase letters and spaces (5 to 100 characters).', candName);
				return false;
			}
		}

		// 2. Father's Name
		const fatherName = document.getElementById('candidateFatherName');
		if (fatherName) {
			fatherName.value = fatherName.value.trim().toUpperCase();
			if (!REGEX_UPPER_SPACE_5_100.test(fatherName.value)) {
				e.preventDefault();
				showError("Father's Name must contain only uppercase letters and spaces (5 to 100 characters).", fatherName);
				return false;
			}
		}

		// 3. Mother's Name
		const motherName = document.getElementById('candidateMotherName');
		if (motherName) {
			motherName.value = motherName.value.trim().toUpperCase();
			if (!REGEX_UPPER_SPACE_5_100.test(motherName.value)) {
				e.preventDefault();
				showError("Mother's Name must contain only uppercase letters and spaces (5 to 100 characters).", motherName);
				return false;
			}
		}

		// 4. Gender
		const gender = document.getElementById('gender');
		if (gender && !gender.value) {
			e.preventDefault();
			showError('Please select Gender.', gender);
			return false;
		}

		// 5. Date of Birth
		const dob = document.getElementById('dateOfBirth');
		if (dob) {
			const dobDate = parseISO(dob.value.trim());
			if (!dobDate) {
				e.preventDefault();
				showError('Please select a valid Date of Birth.', dob);
				return false;
			}
			if (dobDate < minDate || dobDate > today) {
				e.preventDefault();
				showError('Date of Birth must be between 01-01-' + MIN_YEAR + ' and today.', dob);
				return false;
			}
		}

		// 6. SSC Passed Examination (Month & Year)
		const monthSel = document.getElementById('sscExamMonth');
		const yearSel = document.getElementById('sscExamYear');
		const sscHidden = document.getElementById('sscPassedExamination');
		if (monthSel && yearSel) {
			const mVal = monthSel.value;
			const yVal = parseInt(yearSel.value, 10);
			if (!mVal || isNaN(yVal)) {
				e.preventDefault();
				showError('Please select both Month and Year for SSC Passed Examination.', !mVal ? monthSel : yearSel);
				return false;
			}
			if (yVal < MIN_YEAR || yVal > today.getFullYear()) {
				e.preventDefault();
				showError('SSC Passed Examination year must be between ' + MIN_YEAR + ' and ' + today.getFullYear() + '.', yearSel);
				return false;
			}
			const mIdx = MONTHS.indexOf(mVal);
			if (yVal === today.getFullYear() && mIdx > today.getMonth()) {
				e.preventDefault();
				showError('SSC Passed Examination cannot be a future month.', monthSel);
				return false;
			}
			if (sscHidden) {
				sscHidden.value = mVal + '-' + yVal;
			}
		}

		// 7. Hall Ticket Number (6 to 10 digits)
		const htNo = document.getElementById('hallTicketNo');
		if (htNo) {
			htNo.value = htNo.value.trim();
			if (!REGEX_HALL_TICKET.test(htNo.value)) {
				e.preventDefault();
				showError('Hall Ticket Number must contain only digits (6 to 10 digits).', htNo);
				return false;
			}
		}

		// 8. Batch Year
		const batchYear = document.getElementById('batchYear');
		if (batchYear && !batchYear.value) {
			e.preventDefault();
			showError('Please select SSC Batch Year.', batchYear);
			return false;
		}

		// 9. Pass Type
		const passType = document.getElementById('passType');
		if (passType && !passType.value) {
			e.preventDefault();
			showError('Please select Pass Type.', passType);
			return false;
		}

		// 10. Division
		const division = document.getElementById('division');
		if (division && !division.value) {
			e.preventDefault();
			showError('Please select Division.', division);
			return false;
		}

		// 11. School Name (uppercase letters, spaces, dots, commas, 5-100)
		const schoolName = document.getElementById('schoolName');
		if (schoolName) {
			schoolName.value = schoolName.value.trim().toUpperCase();
			if (!REGEX_UPPER_SPACE_DOT_COMMA_5_100.test(schoolName.value)) {
				e.preventDefault();
				showError('School Name must contain only uppercase letters, spaces, dots, and commas (5 to 100 characters).', schoolName);
				return false;
			}
		}

		// 12. School Address (uppercase letters, numbers, spaces, dots, hyphens, commas, 5-100)
		const schoolAddress = document.getElementById('schoolAddress');
		if (schoolAddress) {
			schoolAddress.value = schoolAddress.value.trim().toUpperCase();
			if (!REGEX_SCHOOL_ADDRESS.test(schoolAddress.value)) {
				e.preventDefault();
				showError('School Address must contain only uppercase letters, numbers, spaces, dots, hyphens, and commas (5 to 100 characters).', schoolAddress);
				return false;
			}
		}

		// 13. Total Marks (3 digits, starting zero not allowed)
		const totalMarks = document.getElementById('totalMarks');
		if (totalMarks) {
			const tv = totalMarks.value.trim();
			if (!REGEX_MARKS_3_DIGIT.test(tv)) {
				e.preventDefault();
				showError('Total Marks must be a 3-digit number without a leading zero (100 to 999).', totalMarks);
				return false;
			}
		}

		// 14. Obtained Marks (3 digits, starting zero not allowed, <= Total Marks)
		const obtainedMarks = document.getElementById('obtainedMarks');
		if (obtainedMarks) {
			const ov = obtainedMarks.value.trim();
			if (!REGEX_MARKS_3_DIGIT.test(ov)) {
				e.preventDefault();
				showError('Obtained Marks must be a 3-digit number without a leading zero (100 to 999).', obtainedMarks);
				return false;
			}
			if (totalMarks && parseInt(ov, 10) > parseInt(totalMarks.value.trim(), 10)) {
				e.preventDefault();
				showError('Obtained Marks cannot exceed Total Marks.', obtainedMarks);
				return false;
			}
		}

		return true;
	}

	document.addEventListener('DOMContentLoaded', function () {
		const form = document.getElementById('academicForm');
		if (!form) return;

		bindUpperSpaceOnly('candidateName');
		bindUpperSpaceOnly('candidateFatherName');
		bindUpperSpaceOnly('candidateMotherName');

		bindDigitsOnly('hallTicketNo', 10, false);

		bindUpperSpaceDotCommaOnly('schoolName');
		bindSchoolAddress('schoolAddress');

		bindDigitsOnly('totalMarks', 3, true);
		bindDigitsOnly('obtainedMarks', 3, true);

		form.addEventListener('submit', validateForm);
	});
})();
