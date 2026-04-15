// Base URL for the Java Servlets API
const API_BASE_URL = '/api'; // Adjusted if deployed in a root context or modify based on Tomcat path like '/LostAndFoundApp/api'

// --- Handle Form Submissions ---
const reportLostForm = document.getElementById('reportLostForm');
const reportFoundForm = document.getElementById('reportFoundForm');

if (reportLostForm) {
    reportLostForm.addEventListener('submit', (e) => submitForm(e, reportLostForm));
}

if (reportFoundForm) {
    reportFoundForm.addEventListener('submit', (e) => submitForm(e, reportFoundForm));
}

function submitForm(event, formElement) {
    event.preventDefault(); // Prevent normal form submission
    
    // Gather form data and encode it
    const formData = new FormData(formElement);
    const urlEncodedData = new URLSearchParams(formData).toString();
    
    const messageDiv = document.getElementById('formMessage');
    messageDiv.textContent = "Submitting...";
    messageDiv.style.color = "#333";

    // Send POST request to ReportItemServlet
    fetch(`${API_BASE_URL}/report`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        body: urlEncodedData
    })
    .then(response => {
        if (!response.ok) {
            throw new Error('Network response was not ok');
        }
        return response.json();
    })
    .then(result => {
        if (result.success) {
            messageDiv.textContent = "Successfully reported!";
            messageDiv.style.color = "green";
            formElement.reset(); // clear form
            
            // Save to localStorage for edit features
            if (result.id && result.type) {
                let myReports = JSON.parse(localStorage.getItem('my_reports') || '[]');
                myReports.push({id: result.id, type: result.type});
                localStorage.setItem('my_reports', JSON.stringify(myReports));
            }
        } else {
            messageDiv.textContent = "Failed to report: " + (result.message || "Unknown error");
            messageDiv.style.color = "red";
        }
    })
    .catch(error => {
        console.error('Error:', error);
        messageDiv.textContent = "An error occurred while connecting to the server.";
        messageDiv.style.color = "red";
    });
}

// --- Fetch Items ---
function fetchItems(type) {
    const container = document.getElementById('itemsContainer');
    
    fetch(`${API_BASE_URL}/items?type=${type}`)
        .then(response => response.json())
        .then(data => {
            renderItems(data, container, type);
        })
        .catch(error => {
            console.error('Error fetching items:', error);
            container.innerHTML = `<div class="empty-state">Error loading items. Is the backend running?</div>`;
        });
}

// --- Search Items ---
function searchItems(type) {
    const searchInput = document.getElementById('searchInput').value.trim();
    const container = document.getElementById('itemsContainer');
    
    if (!searchInput) {
        fetchItems(type);
        return;
    }
    
    fetch(`${API_BASE_URL}/search?type=${type}&q=${encodeURIComponent(searchInput)}`)
        .then(response => response.json())
        .then(data => {
            renderItems(data, container, type);
        })
        .catch(error => {
            console.error('Error searching items:', error);
            container.innerHTML = `<div class="empty-state">Error searching items.</div>`;
        });
}

// Allow Enter key to trigger search
const searchInputEl = document.getElementById('searchInput');
if (searchInputEl) {
    searchInputEl.addEventListener('keypress', function (e) {
        if (e.key === 'Enter') {
            // Determine type by checking URL
            const type = window.location.pathname.includes('lost') ? 'lost' : 'found';
            searchItems(type);
        }
    });
}

// --- Render Helper ---
function renderItems(items, container, type) {
    container.innerHTML = '';
    
    const myReports = JSON.parse(localStorage.getItem('my_reports') || '[]');
    
    if (!items || items.length === 0) {
        container.innerHTML = `<div class="empty-state">No items have been reported yet.</div>`;
        return;
    }
    
    items.forEach(item => {
        const dateLabel = type === 'lost' ? 'Lost on' : 'Found on';
        const cardClass = type === 'lost' ? 'item-card' : 'item-card found';
        
        // Check if the current browser owns this report
        const isMine = myReports.some(r => r.id === item.id && r.type === type);
        const editButtonHtml = isMine ? `<div style="margin-top: 15px;"><button class="btn btn-primary" onclick="window.location.href='edit-item.html?id=${item.id}&type=${type}'" style="padding: 5px 15px; font-size: 0.9em;">Edit Report</button></div>` : '';
        
        const cardHtml = `
            <div class="${cardClass}">
                <div class="card-header">
                    <h3>${escapeHtml(item.itemName)}</h3>
                    <span class="card-category">${escapeHtml(item.category)}</span>
                </div>
                <div class="card-body">
                    <p><strong>Location:</strong> ${escapeHtml(item.location || 'Not specified')}</p>
                    <p><strong>${dateLabel}:</strong> ${escapeHtml(item.date)}</p>
                    <p><strong>Email:</strong> <a href="mailto:${escapeHtml(item.contactEmail)}">${escapeHtml(item.contactEmail)}</a></p>
                    <p><strong>Phone:</strong> ${escapeHtml(item.mobileNumber)}</p>
                    <p><strong>Address:</strong> ${escapeHtml(item.homeAddress)}</p>
                    
                    ${item.description ? `<div class="card-desc">${escapeHtml(item.description)}</div>` : ''}
                    ${editButtonHtml}
                </div>
            </div>
        `;
        
        container.innerHTML += cardHtml;
    });
}

// Helper to prevent XSS in displayed data
function escapeHtml(unsafe) {
    if (!unsafe) return '';
    return unsafe
         .toString()
         .replace(/&/g, "&amp;")
         .replace(/</g, "&lt;")
         .replace(/>/g, "&gt;")
         .replace(/"/g, "&quot;")
         .replace(/'/g, "&#039;");
}
