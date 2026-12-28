/**
 * SSC Academic Details Form – Calendar, Dynamic Dropdowns & Validations
 * Location: /static/js/education_ssc_js/sscAcademicDetails.js
 */
(function () {
	'use strict';

	const MIN_YEAR = 1947;
	const MONTHS = [
		'January', 'February', 'March', 'April', 'May', 'June',
		'July', 'August', 'September', 'October', 'November', 'December'
	];
	const WEEKDAYS = ['Su', 'Mo', 'Tu', 'We', 'Th', 'Fr', 'Sa'];

	function getToday() {
		const now = new Date();
		return new Date(now.getFullYear(), now.getMonth(), now.getDate());
	}

	function pad2(n) {
		return n < 10 ? '0' + n : String(n);
	}

	function formatISO(date) {
		return date.getFullYear() + '-' + pad2(date.getMonth() + 1) + '-' + pad2(date.getDate());
	}

	function parseISO(str) {
		if (!str || !/^\d{4}-\d{2}-\d{2}$/.test(str)) return null;
		const parts = str.split('-').map(Number);
		const d = new Date(parts[0], parts[1] - 1, parts[2]);
		if (d.getFullYear() !== parts[0] || d.getMonth() !== parts[1] - 1 || d.getDate() !== parts[2]) {
			return null;
		}
		return d;
	}

	/* ================================================================
	   1. MODERN DATE OF BIRTH CALENDAR (1947-01-01 to Today)
	   ================================================================ */
	let dobPopup = null;
	let dobInput = null;
	let calViewYear = 2000;
	let calViewMonth = 0;

	function buildDobCalendar() {
		const input = document.getElementById('dateOfBirth');
		if (!input) return;
		dobInput = input;

		const today = getToday();
		const minDate = new Date(MIN_YEAR, 0, 1);

		input.setAttribute('readonly', 'readonly');
		input.setAttribute('autocomplete', 'off');
		input.setAttribute('data-min', formatISO(minDate));
		input.setAttribute('data-max', formatISO(today));
		input.style.cursor = 'pointer';
		input.style.backgroundColor = '#fff';

		// Create popup container
		if (document.getElementById('modernDobCalendar')) {
			dobPopup = document.getElementById('modernDobCalendar');
			return;
		}

		dobPopup = document.createElement('div');
		dobPopup.id = 'modernDobCalendar';
		dobPopup.className = 'modern-cal-popup';
		dobPopup.setAttribute('role', 'dialog');
		dobPopup.setAttribute('aria-label', 'Choose Date of Birth');
		dobPopup.style.display = 'none';

		// Header: prev | month select | year select | next
		const header = document.createElement('div');
		header.className = 'modern-cal-header';

		const prevBtn = document.createElement('button');
		prevBtn.type = 'button';
		prevBtn.className = 'modern-cal-nav';
		prevBtn.innerHTML = '<i class="fa-solid fa-chevron-left"></i>';
		prevBtn.title = 'Previous Month';
		prevBtn.addEventListener('click', function () {
			if (calViewMonth === 0) {
				if (calViewYear > MIN_YEAR) {
					calViewYear--;
					calViewMonth = 11;
				}
			} else {
				calViewMonth--;
			}
			renderDobCalendar();
		});

		const monthSel = document.createElement('select');
		monthSel.id = 'dobCalMonth';
		monthSel.className = 'modern-cal-select';
		MONTHS.forEach(function (m, idx) {
			const opt = document.createElement('option');
			opt.value = idx;
			opt.textContent = m;
			monthSel.appendChild(opt);
		});
		monthSel.addEventListener('change', function () {
			calViewMonth = parseInt(this.value, 10);
			renderDobCalendar();
		});

		const yearSel = document.createElement('select');
		yearSel.id = 'dobCalYear';
		yearSel.className = 'modern-cal-select';
		for (let y = today.getFullYear(); y >= MIN_YEAR; y--) {
			const opt = document.createElement('option');
			opt.value = y;
			opt.textContent = y;
			yearSel.appendChild(opt);
		}
		yearSel.addEventListener('change', function () {
			calViewYear = parseInt(this.value, 10);
			clampViewToToday();
			renderDobCalendar();
		});

		const nextBtn = document.createElement('button');
		nextBtn.type = 'button';
		nextBtn.className = 'modern-cal-nav';
		nextBtn.innerHTML = '<i class="fa-solid fa-chevron-right"></i>';
		nextBtn.title = 'Next Month';
		nextBtn.addEventListener('click', function () {
			const t = getToday();
			if (calViewYear === t.getFullYear() && calViewMonth >= t.getMonth()) {
				return;
			}
			if (calViewMonth === 11) {
				if (calViewYear < t.getFullYear()) {
					calViewYear++;
					calViewMonth = 0;
				}
			} else {
				calViewMonth++;
			}
			renderDobCalendar();
		});

		header.appendChild(prevBtn);
		header.appendChild(monthSel);
		header.appendChild(yearSel);
		header.appendChild(nextBtn);

		// Weekday row
		const weekRow = document.createElement('div');
		weekRow.className = 'modern-cal-weekdays';
		WEEKDAYS.forEach(function (wd) {
			const span = document.createElement('span');
			span.textContent = wd;
			weekRow.appendChild(span);
		});

		// Days grid
		const grid = document.createElement('div');
		grid.id = 'dobCalGrid';
		grid.className = 'modern-cal-grid';

		// Footer
		const footer = document.createElement('div');
		footer.className = 'modern-cal-footer';

		const clearBtn = document.createElement('button');
		clearBtn.type = 'button';
		clearBtn.className = 'modern-cal-foot-btn';
		clearBtn.textContent = 'Clear';
		clearBtn.addEventListener('click', function () {
			if (dobInput) {
				dobInput.value = '';
				dobInput.dispatchEvent(new Event('change'));
			}
			hideDobCalendar();
		});

		const todayBtn = document.createElement('button');
		todayBtn.type = 'button';
		todayBtn.className = 'modern-cal-foot-btn modern-cal-foot-today';
		todayBtn.textContent = 'Today';
		todayBtn.addEventListener('click', function () {
			const t = getToday();
			if (dobInput) {
				dobInput.value = formatISO(t);
				dobInput.dispatchEvent(new Event('change'));
			}
			hideDobCalendar();
		});

		footer.appendChild(clearBtn);
		footer.appendChild(todayBtn);

		dobPopup.appendChild(header);
		dobPopup.appendChild(weekRow);
		dobPopup.appendChild(grid);
		dobPopup.appendChild(footer);

		// Attach popup inside wrapper if present, else body
		const wrapper = input.closest('.dob-input-wrapper') || input.parentElement;
		wrapper.style.position = 'relative';
		wrapper.appendChild(dobPopup);

		// Open on input click or icon button click
		input.addEventListener('click', function (e) {
			e.stopPropagation();
			openDobCalendar();
		});
		const iconBtn = document.getElementById('dobCalendarBtn');
		if (iconBtn) {
			iconBtn.addEventListener('click', function (e) {
				e.stopPropagation();
				openDobCalendar();
			});
		}

		// Close when clicking outside
		document.addEventListener('click', function (e) {
			if (!dobPopup || dobPopup.style.display === 'none') return;
			if (!dobPopup.contains(e.target) && e.target !== dobInput && e.target !== iconBtn &&
				!(iconBtn && iconBtn.contains(e.target))) {
				hideDobCalendar();
			}
		});

		// Close on Escape
		document.addEventListener('keydown', function (e) {
			if (e.key === 'Escape') hideDobCalendar();
		});
	}

	function clampViewToToday() {
		const t = getToday();
		if (calViewYear > t.getFullYear()) calViewYear = t.getFullYear();
		if (calViewYear < MIN_YEAR) calViewYear = MIN_YEAR;
		if (calViewYear === t.getFullYear() && calViewMonth > t.getMonth()) {
			calViewMonth = t.getMonth();
		}
	}

	function openDobCalendar() {
		if (!dobPopup || !dobInput) return;
		const today = getToday();
		const selected = parseISO(dobInput.value);
		if (selected && selected.getFullYear() >= MIN_YEAR && selected <= today) {
			calViewYear = selected.getFullYear();
			calViewMonth = selected.getMonth();
		} else {
			// Default view to current year/month (or 2000 for convenience? User asked 1947..today)
			calViewYear = Math.min(2000, today.getFullYear());
			calViewMonth = 0;
		}
		clampViewToToday();
		renderDobCalendar();
		dobPopup.style.display = 'block';
	}

	function hideDobCalendar() {
		if (dobPopup) dobPopup.style.display = 'none';
	}

	function renderDobCalendar() {
		const today = getToday();
		const minDate = new Date(MIN_YEAR, 0, 1);
		const selected = dobInput ? parseISO(dobInput.value) : null;

		const monthSel = document.getElementById('dobCalMonth');
		const yearSel = document.getElementById('dobCalYear');
		const grid = document.getElementById('dobCalGrid');
		if (!monthSel || !yearSel || !grid) return;

		yearSel.value = calViewYear;
		monthSel.value = calViewMonth;

		// Disable future months when viewing current year
		Array.from(monthSel.options).forEach(function (opt) {
			const m = parseInt(opt.value, 10);
			opt.disabled = (calViewYear === today.getFullYear() && m > today.getMonth());
		});

		grid.innerHTML = '';
		const firstDay = new Date(calViewYear, calViewMonth, 1).getDay();
		const daysInMonth = new Date(calViewYear, calViewMonth + 1, 0).getDate();

		// Blank leading cells
		for (let i = 0; i < firstDay; i++) {
			const empty = document.createElement('span');
			empty.className = 'modern-cal-empty';
			grid.appendChild(empty);
		}

		// Day buttons
		for (let day = 1; day <= daysInMonth; day++) {
			const cellDate = new Date(calViewYear, calViewMonth, day);
			const btn = document.createElement('button');
			btn.type = 'button';
			btn.className = 'modern-cal-day';
			btn.textContent = day;

			const isDisabled = cellDate < minDate || cellDate > today;
			if (isDisabled) {
				btn.disabled = true;
				btn.classList.add('disabled');
			}
			if (cellDate.getTime() === today.getTime()) {
				btn.classList.add('today');
			}
			if (selected && cellDate.getTime() === selected.getTime()) {
				btn.classList.add('selected');
			}

			if (!isDisabled) {
				btn.addEventListener('click', function () {
					if (dobInput) {
						dobInput.value = formatISO(cellDate);
						dobInput.classList.remove('is-invalid');
						dobInput.dispatchEvent(new Event('change'));
					}
					hideDobCalendar();
				});
			}
			grid.appendChild(btn);
		}
	}

	/* ================================================================
	   2. SSC PASSED EXAMINATION (Month + Year dropdown, 1947..Current)
	   ================================================================ */
	function populateSscExamDropdowns() {
		const monthSel = document.getElementById('sscExamMonth');
		const yearSel = document.getElementById('sscExamYear');
		if (!monthSel || !yearSel) return;

		const today = getToday();
		const currentYear = today.getFullYear();

		// Months
		monthSel.innerHTML = '<option value="">Select Month</option>';
		MONTHS.forEach(function (m) {
			const opt = document.createElement('option');
			opt.value = m;
			opt.textContent = m;
			monthSel.appendChild(opt);
		});

		// Years: 1947 to current year (no future years)
		yearSel.innerHTML = '<option value="">Select Year</option>';
		for (let y = currentYear; y >= MIN_YEAR; y--) {
			const opt = document.createElement('option');
			opt.value = y;
			opt.textContent = y;
			yearSel.appendChild(opt);
		}

		yearSel.addEventListener('change', function () {
			updateSscExamMonthAvailability();
			syncSscExamHidden();
		});
		monthSel.addEventListener('change', syncSscExamHidden);
	}

	function updateSscExamMonthAvailability() {
		const monthSel = document.getElementById('sscExamMonth');
		const yearSel = document.getElementById('sscExamYear');
		if (!monthSel || !yearSel) return;

		const today = getToday();
		const selectedYear = parseInt(yearSel.value, 10);
		const isCurrentYear = (!isNaN(selectedYear) && selectedYear === today.getFullYear());

		Array.from(monthSel.options).forEach(function (opt, idx) {
			if (!opt.value) {
				opt.disabled = false;
				return;
			}
			const monthIndex = idx - 1; // 0-based
			const disableFuture = isCurrentYear && monthIndex > today.getMonth();
			opt.disabled = disableFuture;
		});

		// If currently selected month became disabled, clear it
		const curOpt = monthSel.options[monthSel.selectedIndex];
		if (curOpt && curOpt.disabled) {
			monthSel.value = '';
		}
	}

	function syncSscExamHidden() {
		const hidden = document.getElementById('sscPassedExamination');
		const monthSel = document.getElementById('sscExamMonth');
		const yearSel = document.getElementById('sscExamYear');
		if (!hidden || !monthSel || !yearSel) return;

		if (monthSel.value && yearSel.value) {
			hidden.value = monthSel.value + '-' + yearSel.value;
		} else {
			hidden.value = '';
		}
	}

	function setSscExamValue(rawValue) {
		const hidden = document.getElementById('sscPassedExamination');
		const monthSel = document.getElementById('sscExamMonth');
		const yearSel = document.getElementById('sscExamYear');
		if (!hidden || !monthSel || !yearSel) return;

		monthSel.value = '';
		yearSel.value = '';
		hidden.value = rawValue || '';

		if (!rawValue) {
			updateSscExamMonthAvailability();
			return;
		}

		// Expected format: "March-2020" or "March 2020"
		const parts = rawValue.trim().split(/[-\s]+/);
		if (parts.length === 2) {
			const mVal = parts[0];
			const yVal = parts[1];
			yearSel.value = yVal;
			updateSscExamMonthAvailability();
			const matchedMonth = MONTHS.find(function (m) {
				return m.toLowerCase() === mVal.toLowerCase() || m.substring(0, 3).toLowerCase() === mVal.toLowerCase();
			});
			if (matchedMonth) {
				monthSel.value = matchedMonth;
			}
			syncSscExamHidden();
		} else {
			updateSscExamMonthAvailability();
		}
	}

	/* ================================================================
	   3. SSC BATCH YEAR DROPDOWN (1947-1948, 1948-1949, .. upto current year)
	   ================================================================ */
	function populateBatchYearDropdown() {
		const batchSel = document.getElementById('batchYear');
		if (!batchSel) return;

		const currentYear = getToday().getFullYear();
		const selectedBatch = batchSel.getAttribute('data-selected') || '';
		batchSel.innerHTML = '<option value="">Select Batch Year</option>';
		for (let y = MIN_YEAR; y < currentYear; y++) {
			const label = y + '-' + (y + 1);
			const opt = document.createElement('option');
			opt.value = label;
			opt.textContent = label;
			if (selectedBatch && selectedBatch === label) {
				opt.selected = true;
			}
			batchSel.appendChild(opt);
		}
	}

	/* ================================================================
	   4. INIT ON DOM READY (Validations live in sscAcademicValidation.js)
	   ================================================================ */
	document.addEventListener('DOMContentLoaded', function () {
		buildDobCalendar();
		populateSscExamDropdowns();
		populateBatchYearDropdown();

		// Pre-select existing SSC Passed Examination Month & Year on direct form load
		const sscExamHidden = document.getElementById('sscPassedExamination');
		if (sscExamHidden && sscExamHidden.value) {
			setSscExamValue(sscExamHidden.value);
		}

		// Auto-calculate percentage
		const totalField = document.getElementById('totalMarks');
		const obtainedField = document.getElementById('obtainedMarks');
		const pctField = document.getElementById('percentage');
		if (totalField && obtainedField && pctField) {
			function calcPct() {
				const t = parseFloat(totalField.value);
				const o = parseFloat(obtainedField.value);
				if (!isNaN(t) && !isNaN(o) && t > 0 && o >= 0 && o <= t) {
					pctField.value = ((o / t) * 100).toFixed(2);
				} else {
					pctField.value = '';
				}
			}
			totalField.addEventListener('input', calcPct);
			obtainedField.addEventListener('input', calcPct);
		}
	});
})();
