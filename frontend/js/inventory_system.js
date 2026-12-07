const INVENTORY_API_BASE_URL = window.location.port === "8081" ? "" : "http://localhost:8081";

const userNameEl = document.getElementById("logged_in_user_name");
const userEmailEl = document.getElementById("logged_in_user_email");
const userAvatarEl = document.getElementById("user_avatar_initial");
const signOutBtn = document.getElementById("sign_out_btn");

const addItemForm = document.getElementById("add_item_form");
const itemNameInput = document.getElementById("item_name");
const itemQuantityInput = document.getElementById("item_quantity");
const itemPriceInput = document.getElementById("item_price");
const itemCategorySelect = document.getElementById("item_category");
const addItemBtn = document.getElementById("add_item_btn");

const searchCategoryForm = document.getElementById("search_category_form");
const searchCategorySelect = document.getElementById("search_category");
const searchCategoryBtn = document.getElementById("search_category_btn");
const resetSearchBtn = document.getElementById("reset_search_btn");

const selectAllCheckbox = document.getElementById("select_all_items");
const deleteSelectedBtn = document.getElementById("delete_selected_btn");
const inventoryTableBody = document.getElementById("inventory_table_body");

const addItemCard = document.querySelector(".add_item_card");
const inventoryListCard = document.querySelector(".inventory_list_card");

let currentUser = null;
let inventoryItems = [];
let activeCategory = "all";

function createStatusBanner(container, referenceNode) {
    const banner = document.createElement("div");
    banner.setAttribute("role", "status");
    banner.setAttribute("aria-live", "polite");
    banner.hidden = true;
    banner.style.marginBottom = "14px";
    banner.style.padding = "10px 14px";
    banner.style.borderRadius = "8px";
    banner.style.fontSize = "13px";
    banner.style.fontWeight = "600";
    banner.style.lineHeight = "1.4";
    container.insertBefore(banner, referenceNode);
    return banner;
}

const addFormStatusEl = createStatusBanner(addItemCard, addItemForm);
const listStatusEl = createStatusBanner(inventoryListCard, searchCategoryForm);

function showBanner(bannerEl, message, type) {
    bannerEl.textContent = message;
    if (type === "success") {
        bannerEl.style.backgroundColor = "#ECFDF3";
        bannerEl.style.color = "#027A48";
        bannerEl.style.border = "1px solid #ABEFC6";
    } else {
        bannerEl.style.backgroundColor = "#FEF3F2";
        bannerEl.style.color = "#B42318";
        bannerEl.style.border = "1px solid #FECDCA";
    }
    bannerEl.hidden = false;
}

function clearBanner(bannerEl) {
    bannerEl.textContent = "";
    bannerEl.hidden = true;
}

function escapeHtml(value) {
    return String(value)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#39;");
}

function loadLoggedInUser() {
    const rawUser = localStorage.getItem("loggedInUser");
    if (!rawUser) {
        userNameEl.textContent = "Not signed in";
        userEmailEl.textContent = "";
        userAvatarEl.textContent = "?";
        return null;
    }

    try {
        const user = JSON.parse(rawUser);
        const displayName = user?.name?.trim() || user?.email?.trim() || "User";
        const email = user?.email?.trim() || "";

        userNameEl.textContent = displayName;
        userEmailEl.textContent = email && email !== displayName ? email : "";
        userAvatarEl.textContent = displayName.charAt(0).toUpperCase();

        if (user?.id === undefined || user?.id === null || Number.isNaN(Number(user.id))) {
            userNameEl.textContent = "Not signed in";
            userEmailEl.textContent = "";
            userAvatarEl.textContent = "?";
            return null;
        }
        return user;
    } catch (error) {
        console.error("Failed to parse loggedInUser from localStorage:", error);
        userNameEl.textContent = "Not signed in";
        userEmailEl.textContent = "";
        userAvatarEl.textContent = "?";
        return null;
    }
}

function getAuthHeaders(includeJson = false, includeEmail = false) {
    const headers = {
        "X-User-Id": String(currentUser.id),
    };
    // Include X-User-Email on product creation so inventory-service can send item-added email notifications
    if (includeEmail && currentUser?.email) {
        headers["X-User-Email"] = String(currentUser.email).trim();
    }
    if (includeJson) {
        headers["Content-Type"] = "application/json";
    }
    return headers;
}

async function parseResponseBody(response) {
    const text = await response.text();
    if (!text) return null;
    try {
        return JSON.parse(text);
    } catch {
        return text;
    }
}

function extractErrorMessage(data, fallbackMessage) {
    if (!data) return fallbackMessage;
    if (typeof data === "string") return data;
    if (data.message) return data.message;
    if (data.fieldError && typeof data.fieldError === "object") {
        const firstMsg = Object.values(data.fieldError)[0];
        if (firstMsg) return String(firstMsg);
    }
    if (Array.isArray(data.errors) && data.errors.length > 0) {
        const firstErr = data.errors[0]?.defaultMessage || data.errors[0]?.message;
        if (firstErr) return String(firstErr);
    }
    if (data.error) return data.error;
    return fallbackMessage;
}

function buildGetProductsUrl(category) {
    // Always pass ?category= because ProductsController checks !category.isBlank() without a null guard.
    const categoryParam = category && category !== "all" ? category : "";
    return `${INVENTORY_API_BASE_URL}?category=${encodeURIComponent(categoryParam)}`;
}

function updateSelectAllState() {
    const checkboxes = Array.from(inventoryTableBody.querySelectorAll(".item_checkbox"));
    if (checkboxes.length === 0) {
        selectAllCheckbox.checked = false;
        selectAllCheckbox.indeterminate = false;
        return;
    }
    const checkedCount = checkboxes.filter((cb) => cb.checked).length;
    selectAllCheckbox.checked = checkedCount === checkboxes.length;
    selectAllCheckbox.indeterminate = checkedCount > 0 && checkedCount < checkboxes.length;
}

function renderEmptyTable(message) {
    inventoryTableBody.innerHTML = `
        <tr>
            <td colspan="6" style="text-align: center; padding: 28px 16px; color: #6B7280;">
                ${escapeHtml(message)}
            </td>
        </tr>
    `;
    updateSelectAllState();
}

function renderInventoryTable(items) {
    if (!Array.isArray(items) || items.length === 0) {
        const emptyMsg =
            activeCategory && activeCategory !== "all"
                ? `No items found in "${activeCategory}".`
                : "No inventory items yet. Add your first product on the left.";
        renderEmptyTable(emptyMsg);
        return;
    }

    inventoryTableBody.innerHTML = items
        .map((item) => {
            const safeName = escapeHtml(item.name);
            const safeCategory = escapeHtml(item.category);
            const quantity = Number(item.quantity ?? 0);
            const price = Number(item.price ?? 0).toFixed(2);
            const maxDelete = Math.max(quantity, 1);

            return `
                <tr data-product-id="${item.id}">
                    <td class="col_check">
                        <input
                            type="checkbox"
                            class="item_checkbox"
                            data-id="${item.id}"
                            aria-label="Select ${safeName}"
                        >
                    </td>
                    <td class="item_name_cell">${safeName}</td>
                    <td><span class="category_badge">${safeCategory}</span></td>
                    <td class="qty_cell">${quantity}</td>
                    <td class="price_cell">&#8377;${price}</td>
                    <td class="col_delete">
                        <div class="delete_qty_control">
                            <input
                                type="number"
                                class="delete_qty_input"
                                min="1"
                                max="${maxDelete}"
                                step="1"
                                value="1"
                                aria-label="Quantity to delete for ${safeName}"
                            >
                            <button
                                type="button"
                                class="delete_qty_btn"
                                data-id="${item.id}"
                            >
                                Delete
                            </button>
                        </div>
                    </td>
                </tr>
            `;
        })
        .join("");

    updateSelectAllState();
}

async function fetchInventory(category = activeCategory) {
    if (!currentUser) {
        renderEmptyTable("Please sign in to view and manage your inventory.");
        return;
    }

    activeCategory = category || "all";

    try {
        const response = await fetch(buildGetProductsUrl(activeCategory), {
            method: "GET",
            headers: getAuthHeaders(false),
        });
        const data = await parseResponseBody(response);

        if (!response.ok) {
            const errMsg = extractErrorMessage(data, `Failed to load inventory (status ${response.status}).`);
            showBanner(listStatusEl, errMsg, "error");
            renderEmptyTable("Unable to load inventory items.");
            return;
        }

        inventoryItems = Array.isArray(data) ? data : [];
        renderInventoryTable(inventoryItems);
    } catch (error) {
        console.error("Failed to fetch inventory:", error);
        showBanner(
            listStatusEl,
            "Unable to reach inventory-service on port 8081. Make sure the backend server is running.",
            "error"
        );
        renderEmptyTable("Could not connect to inventory server.");
    }
}

async function handleAddItem(event) {
    event.preventDefault();
    clearBanner(addFormStatusEl);

    if (!currentUser) {
        showBanner(addFormStatusEl, "Please sign in first before adding items.", "error");
        return;
    }

    const name = itemNameInput.value.trim();
    const category = itemCategorySelect.value.trim();
    const quantity = Number(itemQuantityInput.value);
    const price = Number(itemPriceInput.value);

    if (name.length < 2 || name.length > 200) {
        showBanner(addFormStatusEl, "Item name must be between 2 and 200 characters.", "error");
        return;
    }
    if (!category || category.length < 2 || category.length > 200) {
        showBanner(addFormStatusEl, "Please select a valid category.", "error");
        return;
    }
    if (!Number.isInteger(quantity) || quantity < 1) {
        showBanner(addFormStatusEl, "Quantity must be a whole number of at least 1.", "error");
        return;
    }
    if (!Number.isFinite(price) || price <= 0) {
        showBanner(addFormStatusEl, "Price must be greater than 0.", "error");
        return;
    }

    addItemBtn.disabled = true;
    addItemBtn.textContent = "Adding...";

    try {
        const response = await fetch(`${INVENTORY_API_BASE_URL}`, {
            method: "POST",
            headers: getAuthHeaders(true, true),
            body: JSON.stringify({ name, category, quantity, price }),
        });

        const data = await parseResponseBody(response);

        if (!response.ok) {
            const errMsg = extractErrorMessage(data, `Failed to add item (status ${response.status}).`);
            showBanner(addFormStatusEl, errMsg, "error");
            return;
        }

        addItemForm.reset();
        showBanner(addFormStatusEl, `"${data?.name || name}" added to inventory.`, "success");
        clearBanner(listStatusEl);
        await fetchInventory(activeCategory);
    } catch (error) {
        console.error("Failed to add product:", error);
        showBanner(
            addFormStatusEl,
            "Unable to reach inventory-service on port 8081. Make sure the backend server is running.",
            "error"
        );
    } finally {
        addItemBtn.disabled = false;
        addItemBtn.textContent = "Add Item";
    }
}

async function handleDeleteQuantity(productId, rowEl, buttonEl) {
    clearBanner(listStatusEl);

    if (!currentUser) {
        showBanner(listStatusEl, "Please sign in first to modify inventory.", "error");
        return;
    }

    const item = inventoryItems.find((entry) => Number(entry.id) === Number(productId));
    if (!item) {
        showBanner(listStatusEl, "Item not found in current list. Refreshing...", "error");
        await fetchInventory(activeCategory);
        return;
    }

    const qtyInput = rowEl.querySelector(".delete_qty_input");
    const qtyToDelete = Number(qtyInput?.value);

    if (!Number.isInteger(qtyToDelete) || qtyToDelete < 1) {
        showBanner(listStatusEl, "Please enter a valid whole number quantity to delete (at least 1).", "error");
        return;
    }

    if (item.quantity > 0 && qtyToDelete > item.quantity) {
        showBanner(
            listStatusEl,
            `Cannot delete ${qtyToDelete} of "${item.name}" — only ${item.quantity} in stock.`,
            "error"
        );
        return;
    }

    buttonEl.disabled = true;
    buttonEl.textContent = "...";

    try {
        if (qtyToDelete >= item.quantity) {
            const response = await fetch(`${INVENTORY_API_BASE_URL}/${productId}`, {
                method: "DELETE",
                headers: getAuthHeaders(false),
            });
            const data = await parseResponseBody(response);

            if (!response.ok) {
                const errMsg = extractErrorMessage(data, `Failed to delete item (status ${response.status}).`);
                showBanner(listStatusEl, errMsg, "error");
                return;
            }

            showBanner(listStatusEl, `Removed "${item.name}" from inventory.`, "success");
        } else {
            const remainingQty = item.quantity - qtyToDelete;
            const response = await fetch(`${INVENTORY_API_BASE_URL}/${productId}`, {
                method: "PUT",
                headers: getAuthHeaders(true),
                body: JSON.stringify({
                    name: item.name,
                    category: item.category,
                    quantity: remainingQty,
                    price: item.price,
                }),
            });
            const data = await parseResponseBody(response);

            if (!response.ok) {
                const errMsg = extractErrorMessage(data, `Failed to update quantity (status ${response.status}).`);
                showBanner(listStatusEl, errMsg, "error");
                return;
            }

            showBanner(
                listStatusEl,
                `Removed ${qtyToDelete} from "${item.name}". Remaining stock: ${remainingQty}.`,
                "success"
            );
        }

        await fetchInventory(activeCategory);
    } catch (error) {
        console.error("Failed to update/delete product:", error);
        showBanner(
            listStatusEl,
            "Unable to reach inventory-service on port 8081. Make sure the backend server is running.",
            "error"
        );
    } finally {
        buttonEl.disabled = false;
        buttonEl.textContent = "Delete";
    }
}

async function handleDeleteSelected() {
    clearBanner(listStatusEl);

    if (!currentUser) {
        showBanner(listStatusEl, "Please sign in first to delete items.", "error");
        return;
    }

    const selectedCheckboxes = Array.from(inventoryTableBody.querySelectorAll(".item_checkbox:checked"));
    if (selectedCheckboxes.length === 0) {
        showBanner(listStatusEl, "Select at least one item using the checkboxes to delete.", "error");
        return;
    }

    const selectedIds = selectedCheckboxes.map((cb) => cb.dataset.id).filter(Boolean);

    deleteSelectedBtn.disabled = true;
    deleteSelectedBtn.textContent = "Deleting...";

    try {
        const results = await Promise.allSettled(
            selectedIds.map(async (productId) => {
                const response = await fetch(`${INVENTORY_API_BASE_URL}/${productId}`, {
                    method: "DELETE",
                    headers: getAuthHeaders(false),
                });
                if (!response.ok) {
                    const data = await parseResponseBody(response);
                    throw new Error(extractErrorMessage(data, `Status ${response.status}`));
                }
                return productId;
            })
        );

        const deletedCount = results.filter((res) => res.status === "fulfilled").length;
        const failedCount = results.length - deletedCount;

        if (failedCount > 0) {
            showBanner(
                listStatusEl,
                `Deleted ${deletedCount} item(s), but ${failedCount} failed to delete.`,
                "error"
            );
        } else {
            showBanner(listStatusEl, `Deleted ${deletedCount} selected item(s) successfully.`, "success");
        }

        selectAllCheckbox.checked = false;
        selectAllCheckbox.indeterminate = false;
        await fetchInventory(activeCategory);
    } catch (error) {
        console.error("Bulk delete failed:", error);
        showBanner(listStatusEl, "Failed to delete selected items.", "error");
    } finally {
        deleteSelectedBtn.disabled = false;
        deleteSelectedBtn.textContent = "Delete Selected";
    }
}

if (signOutBtn) {
    signOutBtn.addEventListener("click", () => {
        localStorage.removeItem("loggedInUser");
    });
}

if (addItemForm) {
    addItemForm.addEventListener("submit", handleAddItem);
    addItemForm.addEventListener("reset", () => {
        clearBanner(addFormStatusEl);
    });
}

if (searchCategoryForm) {
    searchCategoryForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        clearBanner(listStatusEl);
        searchCategoryBtn.disabled = true;
        try {
            await fetchInventory(searchCategorySelect.value);
        } finally {
            searchCategoryBtn.disabled = false;
        }
    });

    searchCategoryForm.addEventListener("reset", async () => {
        clearBanner(listStatusEl);
        // Wait for native reset to restore select value to "all"
        setTimeout(() => {
            fetchInventory("all");
        }, 0);
    });
}

if (selectAllCheckbox) {
    selectAllCheckbox.addEventListener("change", () => {
        const checkboxes = inventoryTableBody.querySelectorAll(".item_checkbox");
        checkboxes.forEach((cb) => {
            cb.checked = selectAllCheckbox.checked;
        });
        selectAllCheckbox.indeterminate = false;
    });
}

if (deleteSelectedBtn) {
    deleteSelectedBtn.addEventListener("click", handleDeleteSelected);
}

if (inventoryTableBody) {
    inventoryTableBody.addEventListener("change", (event) => {
        if (event.target.classList.contains("item_checkbox")) {
            updateSelectAllState();
        }
    });

    inventoryTableBody.addEventListener("click", (event) => {
        const deleteBtn = event.target.closest(".delete_qty_btn");
        if (!deleteBtn) return;
        const productId = deleteBtn.dataset.id;
        const rowEl = deleteBtn.closest("tr");
        if (productId && rowEl) {
            handleDeleteQuantity(productId, rowEl, deleteBtn);
        }
    });
}

currentUser = loadLoggedInUser();
if (!currentUser) {
    showBanner(
        listStatusEl,
        "You are not signed in. Please sign in to load and manage your inventory.",
        "error"
    );
    renderEmptyTable("Sign in required to view inventory.");
} else {
    fetchInventory("all");
}
