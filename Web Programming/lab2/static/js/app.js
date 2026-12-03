//
import { validateForm } from "./validation.js";

import {
    setCanvasR,
    redrawAll
} from "./canvas.js";

// Must match your Apache FastCGI endpoint

const API_URL = "/fcgi-bin/server.jar";
const form = document.getElementById("point-form");
const xSelect = document.getElementById("x-select");
const yInput = document.getElementById("y-input");
const rButtons = document.querySelectorAll(".r-button");
const errorBox = document.getElementById("error-box");
const resultsBody = document.getElementById("results-body");
const clearBtn = document.getElementById("clear-btn");

let selectedR = null;
let results = [];

// --------------------
// Error messages
// --------------------

function showError(msg) {
    errorBox.textContent = msg;
}

function clearError() {
    errorBox.textContent = "";
}

// --------------------
// Render history
// --------------------

function renderResults() {
    resultsBody.innerHTML = "";

    results.forEach(entry => {
        const tr = document.createElement("tr");

        const values = [
            entry.x,
            entry.y,
            entry.r,
            entry.hit ? "Попадает" : "Не попадает",
            entry.time,
            entry.scriptMs
        ];

        values.forEach((value, index) => {
            const td = document.createElement("td");

            td.textContent = value ?? "";

            // Result column
            if (index === 3) {
                td.className = entry.hit
                    ? "hit-yes"
                    : "hit-no";
            }

            tr.appendChild(td);
        });

        resultsBody.appendChild(tr);
    });
}

// --------------------
// Update canvas
// --------------------

function updateCanvas() {
    redrawAll(results);
}

// --------------------
// R buttons
// --------------------

rButtons.forEach(btn => {
    btn.addEventListener("click", () => {
        rButtons.forEach(b => {
            b.classList.remove("selected");
        });

        btn.classList.add("selected");

        selectedR = Number(btn.dataset.r);

        setCanvasR(selectedR);

        clearError();
        updateCanvas();
    });
});

// --------------------
// AJAX GET request
// --------------------

form.addEventListener("submit", async e => {
    e.preventDefault();

    const parsed = validateForm({
        xSelect,
        yInput,
        selectedR,
        showError,
        clearError
    });

    if (!parsed) {
        return;
    }

    // Create GET query parameters
    const params = new URLSearchParams({
        x: parsed.xString,
        y: parsed.yString,
        r: parsed.rString
    });

    const url = `${API_URL}?${params.toString()}`;

    try {
        const response = await fetch(url, {
            method: "GET",
            cache: "no-store",
            headers: {
                "Accept": "application/json"
            }
        });

        if (!response.ok) {
            throw new Error(
                `HTTP error: ${response.status}`
            );
        }

        const data = await response.json();

        // Java validation error
        if (!data.success) {
            showError(
                data.message || "Ошибка обработки данных сервером."
            );

            // Keep the existing server history
            updateHistory(data.history);

            return;
        }

        clearError();

        // Update history from Java response
        updateHistory(data.history);

    } catch (error) {
        console.error("FastCGI request failed:", error);

        showError(
            "Не удалось подключиться к серверу. " +
            "Проверьте Apache и FastCGI."
        );
    }
});

// --------------------
// Update server history
// --------------------

function updateHistory(history) {
    if (!Array.isArray(history)) {
        return;
    }

    results = history.map(entry => ({
        ...entry,
        yNumeric: Number(entry.y)
    }));

    renderResults();
    updateCanvas();
}

// --------------------
// Load history on page start
// --------------------

async function loadServerHistory() {
    try {
        const response = await fetch(API_URL, {
            method: "GET",
            headers: {
                "Accept": "application/json"
            }
        });

        if (!response.ok) {
            throw new Error(
                `HTTP error: ${response.status}`
            );
        }

        const data = await response.json();

        updateHistory(data.history);

    } catch (error) {
        console.error(
            "Could not load server history:",
            error
        );
    }
}

// --------------------
// Clear history
// --------------------

// History is stored on the Java server.
// This button currently clears only the displayed history.
// Implement server-side clearing separately if required.

clearBtn.addEventListener("click", async () => {
    clearError();

    try {
        const params = new URLSearchParams({
            action: "clearHistory"
        });

        const response = await fetch(
            `${API_URL}?${params.toString()}`,
            {
                method: "GET",
                headers: {
                    "Accept": "application/json"
                }
            }
        );

        if (!response.ok) {
            throw new Error(`HTTP error: ${response.status}`);
        }

        const data = await response.json();

        if (!data.success) {
            throw new Error("Не удалось очистить историю.");
        }

        // Update the frontend with the empty server history
        updateHistory(data.history);

        clearError();

    } catch (error) {
        console.error("Clear history failed:", error);

        showError(
            "Не удалось очистить историю на сервере."
        );
    }
});

// --------------------
// Initialization
// --------------------

loadServerHistory();
