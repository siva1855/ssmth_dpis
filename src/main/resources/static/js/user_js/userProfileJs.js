(function () {
    'use strict';

    /* ================================================================
       MODERN DATE OF BIRTH CALENDAR (1947-01-01 to Today, DD-MM-YYYY)
       Reference: /static/js/education_ssc_js/sscAcademicDetailsJs.js
       ================================================================ */
    const MIN_YEAR = 1947;
    const MONTHS = [
        'January', 'February', 'March', 'April', 'May', 'June',
        'July', 'August', 'September', 'October', 'November', 'December'
    ];
    const WEEKDAYS = ['Su', 'Mo', 'Tu', 'We', 'Th', 'Fr', 'Sa'];

    let dobPopup = null;
    let dobInput = null;
    let calViewYear = 2000;
    let calViewMonth = 0;

    function getToday() {
        const now = new Date();
        return new Date(now.getFullYear(), now.getMonth(), now.getDate());
    }

    function pad2(n) {
        return n < 10 ? '0' + n : String(n);
    }

    function formatDMY(date) {
        return pad2(date.getDate()) + '-' + pad2(date.getMonth() + 1) + '-' + date.getFullYear();
    }

    function parseDMY(str) {
        if (!str || !/^\d{2}-\d{2}-\d{4}$/.test(str)) return null;
        const parts = str.split('-').map(Number);
        const d = new Date(parts[2], parts[1] - 1, parts[0]);
        if (d.getFullYear() !== parts[2] || d.getMonth() !== parts[1] - 1 || d.getDate() !== parts[0]) {
            return null;
        }
        return d;
    }

    function clampViewToToday() {
        const t = getToday();
        if (calViewYear > t.getFullYear()) calViewYear = t.getFullYear();
        if (calViewYear < MIN_YEAR) calViewYear = MIN_YEAR;
        if (calViewYear === t.getFullYear() && calViewMonth > t.getMonth()) {
            calViewMonth = t.getMonth();
        }
    }

    function buildDobCalendar() {
        const input = document.getElementById('dateOfBirth');
        if (!input) return;
        dobInput = input;

        const today = getToday();
        input.setAttribute('readonly', 'readonly');
        input.setAttribute('autocomplete', 'off');
        input.style.cursor = 'pointer';
        input.style.backgroundColor = '#fff';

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
                dobInput.value = formatDMY(t);
                dobInput.classList.remove('input-error');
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

        const wrapper = input.closest('.dob-input-wrapper') || input.parentElement;
        wrapper.style.position = 'relative';
        wrapper.appendChild(dobPopup);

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

        document.addEventListener('click', function (e) {
            if (!dobPopup || dobPopup.style.display === 'none') return;
            if (!dobPopup.contains(e.target) && e.target !== dobInput && e.target !== iconBtn &&
                !(iconBtn && iconBtn.contains(e.target))) {
                hideDobCalendar();
            }
        });

        document.addEventListener('keydown', function (e) {
            if (e.key === 'Escape') hideDobCalendar();
        });
    }

    function openDobCalendar() {
        if (!dobPopup || !dobInput) return;
        const today = getToday();
        const selected = parseDMY(dobInput.value);
        if (selected && selected.getFullYear() >= MIN_YEAR && selected <= today) {
            calViewYear = selected.getFullYear();
            calViewMonth = selected.getMonth();
        } else {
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
        const selected = dobInput ? parseDMY(dobInput.value) : null;

        const monthSel = document.getElementById('dobCalMonth');
        const yearSel = document.getElementById('dobCalYear');
        const grid = document.getElementById('dobCalGrid');
        if (!monthSel || !yearSel || !grid) return;

        yearSel.value = calViewYear;
        monthSel.value = calViewMonth;

        Array.from(monthSel.options).forEach(function (opt) {
            const m = parseInt(opt.value, 10);
            opt.disabled = (calViewYear === today.getFullYear() && m > today.getMonth());
        });

        grid.innerHTML = '';
        const firstDay = new Date(calViewYear, calViewMonth, 1).getDay();
        const daysInMonth = new Date(calViewYear, calViewMonth + 1, 0).getDate();

        for (let i = 0; i < firstDay; i++) {
            const empty = document.createElement('span');
            empty.className = 'modern-cal-empty';
            grid.appendChild(empty);
        }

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
                        dobInput.value = formatDMY(cellDate);
                        dobInput.classList.remove('input-error');
                        dobInput.dispatchEvent(new Event('change'));
                    }
                    hideDobCalendar();
                });
            }
            grid.appendChild(btn);
        }
    }

    document.addEventListener('DOMContentLoaded', buildDobCalendar);
})();

$(document).ready(function () {

    $(".form-control, .form-select").on("focus", function () {
        $(this).removeClass("input-error");
    });

    /* ===== Live Profile Photo Preview (no client-side validation) ===== */
    $("#profilePhoto").on("change", function () {
        const file = this.files && this.files[0];
        if (!file) {
            return;
        }

        const reader = new FileReader();
        reader.onload = function (e) {
            $("#profilePhotoPreview").attr("src", e.target.result).show();
            $("#profilePhotoPlaceholder").hide();
        };
        reader.readAsDataURL(file);
    });

    /* ===== Same as Present Address Sync (UI convenience, no validation) ===== */
    function syncPermanentAddress() {
        const checked = $("#sameAsPresentAddress").is(":checked");
        if (checked) {
            $("#permanentAddress").val($("#address").val());
            $("#permanentMandal").val($("#mandal").val());
            $("#permanentCity").val($("#city").val());
            $("#permanentState").val($("#state").val());
            $("#permanentPincode").val($("#pincode").val());
            $(".permanent-addr-field").prop("readonly", true).css("background-color", "#f0f4fa");
        } else {
            $(".permanent-addr-field").prop("readonly", false).css("background-color", "");
        }
    }

    $("#sameAsPresentAddress").on("change", syncPermanentAddress);
    $("#address, #mandal, #city, #state, #pincode").on("input", function () {
        if ($("#sameAsPresentAddress").is(":checked")) {
            syncPermanentAddress();
        }
    });
    syncPermanentAddress();

    /* ===== Remove Photo Confirmation ===== */
    $("#removePhotoBtn").on("click", function () {
        Swal.fire({
            title: "Remove Profile Photo?",
            text: "Your current profile photo will be permanently deleted.",
            icon: "warning",
            showCancelButton: true,
            confirmButtonColor: "#dc3545",
            confirmButtonText: "Yes, remove it"
        }).then((result) => {
            if (result.isConfirmed) {
                $("#removePhotoForm").submit();
            }
        });
    });

    /* ===== Save Confirmation (validation handled strictly on server) ===== */
    $("#userProfileForm").on("submit", function (e) {
        e.preventDefault();
        const formEl = e.currentTarget;

        Swal.fire({
            title: "Save Profile Changes",
            text: "Are you sure you want to update your profile?",
            icon: "question",
            showCancelButton: true,
            confirmButtonColor: "#1a4d8f",
            confirmButtonText: "Save"
        }).then((result) => {
            if (result.isConfirmed) {
                formEl.submit();
            }
        });
    });

});
