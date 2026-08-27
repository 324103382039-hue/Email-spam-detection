/**
 * EMAIL SPAM DETECTION SYSTEM - FRONTEND SCRIPT
 */

// Sample Test Data Presets
const SAMPLES = {
    1: {
        subject: "Congratulations You Won",
        body: "Congratulations! You have won $10,000. Click here to claim your free prize."
    },
    2: {
        subject: "Project Meeting",
        body: "Hello team, our project meeting is scheduled tomorrow at 10 AM."
    },
    3: {
        subject: "Free Cash Offer",
        body: "Claim your free cash reward now. Click here immediately."
    },
    4: {
        subject: "Assignment Submission",
        body: "Please submit your assignment before Friday."
    }
};

// DOM Elements
const subjectInput = document.getElementById('email-subject');
const bodyInput = document.getElementById('email-body');
const charCountSpan = document.getElementById('char-count');
const validationAlert = document.getElementById('validation-alert');
const validationMessage = document.getElementById('validation-message');
const btnSubmit = document.getElementById('btn-submit');
const btnSpinner = document.getElementById('btn-spinner');
const btnIcon = document.getElementById('btn-icon');
const btnText = document.getElementById('btn-text');
const btnClear = document.getElementById('btn-clear');

const resultPlaceholder = document.getElementById('result-placeholder');
const resultDisplay = document.getElementById('result-display');
const resultCardSpam = document.getElementById('result-card-spam');
const resultCardHam = document.getElementById('result-card-ham');
const confidenceValue = document.getElementById('confidence-value');
const confidenceBar = document.getElementById('confidence-bar');

const statTotal = document.getElementById('stat-total');
const statSpam = document.getElementById('stat-spam');
const statHam = document.getElementById('stat-ham');
const statRate = document.getElementById('stat-rate');
const historyTbody = document.getElementById('history-tbody');
const historySearch = document.getElementById('history-search');

let emailHistoryData = [];

// Initialize on page load
document.addEventListener('DOMContentLoaded', () => {
    loadEmailHistory();
    loadDashboardStats();

    // Setup input listeners
    bodyInput.addEventListener('input', updateCharCount);
    btnClear.addEventListener('click', clearForm);
});

/**
 * Updates character count indicator for the email body textarea.
 */
function updateCharCount() {
    const count = bodyInput.value.length;
    charCountSpan.textContent = `${count.toLocaleString()} characters`;
}

/**
 * Loads one of the quick test presets into the form.
 */
function loadSample(sampleId) {
    const sample = SAMPLES[sampleId];
    if (sample) {
        subjectInput.value = sample.subject;
        bodyInput.value = sample.body;
        updateCharCount();
        hideValidationAlert();
    }
}

/**
 * Clears form fields and validation warnings.
 */
function clearForm() {
    subjectInput.value = '';
    bodyInput.value = '';
    updateCharCount();
    hideValidationAlert();
    subjectInput.focus();
}

/**
 * Shows an inline validation warning alert.
 */
function showValidationAlert(message) {
    validationMessage.textContent = message;
    validationAlert.classList.remove('d-none');
    validationAlert.classList.add('d-flex');
}

/**
 * Hides the inline validation warning alert.
 */
function hideValidationAlert() {
    validationAlert.classList.add('d-none');
    validationAlert.classList.remove('d-flex');
}

/**
 * Handles form submission and calls POST /api/predict.
 */
async function handleEmailCheck(event) {
    event.preventDefault();

    const subject = subjectInput.value.trim();
    const message = bodyInput.value.trim();

    // Client-side Validation: Handle empty fields
    if (!subject && !message) {
        showValidationAlert("Please enter an email before checking.");
        return;
    }

    hideValidationAlert();
    setLoadingState(true);

    try {
        const response = await fetch('/api/predict', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ subject, message })
        });

        if (!response.ok) {
            const errData = await response.json().catch(() => ({ error: 'Unknown server error' }));
            throw new Error(errData.error || `Server responded with status ${response.status}`);
        }

        const data = await response.json();
        displayPredictionResult(data);

        // Refresh History and Stats
        loadEmailHistory();
        loadDashboardStats();

    } catch (error) {
        console.error('Error analyzing email:', error);
        showValidationAlert(error.message || "Failed to analyze email. Please verify the backend server is running.");
    } finally {
        setLoadingState(false);
    }
}

/**
 * Sets button loading / spinner state.
 */
function setLoadingState(isLoading) {
    if (isLoading) {
        btnSubmit.disabled = true;
        btnSpinner.classList.remove('d-none');
        btnIcon.classList.add('d-none');
        btnText.textContent = 'ANALYZING EMAIL...';
    } else {
        btnSubmit.disabled = false;
        btnSpinner.classList.add('d-none');
        btnIcon.classList.remove('d-none');
        btnText.textContent = 'CHECK EMAIL';
    }
}

/**
 * Renders the classification outcome and confidence score on the result card.
 */
function displayPredictionResult(data) {
    resultPlaceholder.classList.add('d-none');
    resultDisplay.classList.remove('d-none');

    const isSpam = data.prediction === 'SPAM';
    const confidence = typeof data.confidence === 'number' ? data.confidence : parseFloat(data.confidence) || 0.0;

    if (isSpam) {
        resultCardSpam.classList.remove('d-none');
        resultCardHam.classList.add('d-none');
        confidenceBar.className = 'progress-bar bg-danger progress-bar-striped progress-bar-animated';
    } else {
        resultCardHam.classList.remove('d-none');
        resultCardSpam.classList.add('d-none');
        confidenceBar.className = 'progress-bar bg-success progress-bar-striped progress-bar-animated';
    }

    confidenceValue.textContent = `${confidence.toFixed(2)}%`;
    confidenceBar.style.width = `${confidence}%`;
    confidenceBar.setAttribute('aria-valuenow', confidence);
}

/**
 * Fetches email prediction history via GET /api/emails.
 */
async function loadEmailHistory() {
    try {
        const response = await fetch('/api/emails');
        if (response.ok) {
            emailHistoryData = await response.json();
            renderHistoryTable(emailHistoryData);
        } else {
            renderEmptyHistory("Could not retrieve history.");
        }
    } catch (e) {
        console.warn("Could not connect to history endpoint:", e);
        renderEmptyHistory("No connection to database yet.");
    }
}

/**
 * Renders the prediction history table rows.
 */
function renderHistoryTable(records) {
    if (!records || records.length === 0) {
        renderEmptyHistory("No emails analyzed yet. Submit an email above to see records.");
        return;
    }

    let rowsHtml = '';
    records.forEach(item => {
        const isSpam = item.prediction === 'SPAM';
        const badgeClass = isSpam ? 'badge-spam' : 'badge-ham';
        const badgeIcon = isSpam ? '<i class="fa-solid fa-triangle-exclamation me-1"></i>' : '<i class="fa-solid fa-check me-1"></i>';
        const formattedDate = formatDateTime(item.checkedAt);
        const displaySubject = escapeHtml(item.subject || (item.message ? item.message.substring(0, 40) + '...' : '(No Subject)'));

        rowsHtml += `
            <tr>
                <td class="fw-bold text-secondary font-monospace">#${item.id || '-'}</td>
                <td class="text-dark fw-medium">${displaySubject}</td>
                <td>
                    <span class="badge ${badgeClass} px-2 py-1 rounded-pill">
                        ${badgeIcon}${item.prediction}
                    </span>
                </td>
                <td class="fw-semibold">${(item.confidence || 0).toFixed(2)}%</td>
                <td class="text-muted small">${formattedDate}</td>
            </tr>
        `;
    });

    historyTbody.innerHTML = rowsHtml;
}

function renderEmptyHistory(message) {
    historyTbody.innerHTML = `
        <tr>
            <td colspan="5" class="text-center py-4 text-muted">
                <i class="fa-solid fa-inbox me-2"></i> ${escapeHtml(message)}
            </td>
        </tr>
    `;
}

/**
 * Filters the history table based on the search input.
 */
function filterHistoryTable() {
    const query = (historySearch.value || '').toLowerCase().trim();
    if (!query) {
        renderHistoryTable(emailHistoryData);
        return;
    }

    const filtered = emailHistoryData.filter(item => {
        const subject = (item.subject || '').toLowerCase();
        const msg = (item.message || '').toLowerCase();
        const pred = (item.prediction || '').toLowerCase();
        return subject.includes(query) || msg.includes(query) || pred.includes(query);
    });

    renderHistoryTable(filtered);
}

/**
 * Fetches dashboard summary statistics via GET /api/stats.
 */
async function loadDashboardStats() {
    try {
        const response = await fetch('/api/stats');
        if (response.ok) {
            const stats = await response.json();
            statTotal.textContent = (stats.totalEmails || 0).toLocaleString();
            statSpam.textContent = (stats.spamEmails || 0).toLocaleString();
            statHam.textContent = (stats.notSpamEmails || 0).toLocaleString();
            statRate.textContent = `${(stats.spamPercentage || 0).toFixed(2)}%`;
        }
    } catch (e) {
        console.warn("Could not load dashboard statistics:", e);
    }
}

/**
 * Helper to format ISO date strings.
 */
function formatDateTime(isoString) {
    if (!isoString) return '-';
    try {
        const date = new Date(isoString);
        return date.toLocaleString('en-US', {
            month: 'short',
            day: 'numeric',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    } catch (e) {
        return isoString;
    }
}

/**
 * Helper to sanitize HTML.
 */
function escapeHtml(str) {
    if (!str) return '';
    return str
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}
