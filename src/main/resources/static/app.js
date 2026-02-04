// API Configuration
const API_BASE_URL = 'http://localhost:8080/api';

// DOM Elements
const productsGrid = document.getElementById('productsGrid');
const loading = document.getElementById('loading');
const error = document.getElementById('error');
const searchInput = document.getElementById('searchInput');
const categoryFilter = document.getElementById('categoryFilter');
const loginBtn = document.getElementById('loginBtn');
const registerBtn = document.getElementById('registerBtn');
const loginModal = document.getElementById('loginModal');
const registerModal = document.getElementById('registerModal');
const loginClose = document.getElementById('loginClose');
const registerClose = document.getElementById('registerClose');
const loginForm = document.getElementById('loginForm');
const registerForm = document.getElementById('registerForm');

let allProducts = [];

// ===== Initialize =====
document.addEventListener('DOMContentLoaded', function() {
    fetchProducts();
    updateAuthUI();
});

// ===== Modal Functions =====
function openLoginModal() {
    loginModal.style.display = 'block';
}

function openRegisterModal() {
    registerModal.style.display = 'block';
}

function closeLoginModal() {
    loginModal.style.display = 'none';
}

function closeRegisterModal() {
    registerModal.style.display = 'none';
}

function openAddAddressModal() {
    addressModal.style.display = 'block';
}

// Close modals when clicking outside
window.onclick = function(event) {
    if (event.target === loginModal) {
        closeLoginModal();
    }
    if (event.target === registerModal) {
        closeRegisterModal();
    }
};

// ===== Fetch Products from Backend =====
async function fetchProducts() {
    loading.style.display = 'block';
    error.textContent = '';
    error.style.display = 'none';
    productsGrid.innerHTML = '';

    try {
        const response = await fetch(`${API_BASE_URL}/products`);
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        allProducts = await response.json();
        populateCategories();
        displayProducts(allProducts);
    } catch (err) {
        console.error('Error fetching products:', err);
        error.textContent = `Failed to load products. Make sure the backend is running on ${API_BASE_URL}`;
        error.style.display = 'block';
    } finally {
        loading.style.display = 'none';
    }
}

// ===== Populate Category Filter =====
function populateCategories() {
    const categories = [...new Set(allProducts.map(p => p.category))];
    const categorySelect = document.getElementById('categoryFilter');
    categories.forEach(category => {
        const option = document.createElement('option');
        option.value = category;
        option.textContent = category.charAt(0).toUpperCase() + category.slice(1);
        categorySelect.appendChild(option);
    });
}

// ===== Display Products =====
function displayProducts(products) {
    productsGrid.innerHTML = '';

    if (products.length === 0) {
        productsGrid.innerHTML = '<p style="grid-column: 1/-1; text-align: center; padding: 2rem;">No products found</p>';
        return;
    }

    products.forEach(product => {
        const card = createProductCard(product);
        productsGrid.appendChild(card);
    });
}

// ===== Create Product Card =====
function createProductCard(product) {
    const card = document.createElement('div');
    card.className = 'product-card';

    const stockStatus = product.stockQuantity > 10 ? 
        `<span class="stock-available">In Stock (${product.stockQuantity})</span>` : 
        product.stockQuantity > 0 ? 
        `<span class="stock-low">Low Stock (${product.stockQuantity})</span>` : 
        `<span class="stock-low">Out of Stock</span>`;

    card.innerHTML = `
        <div class="product-image">📦</div>
        <div class="product-info">
            <h3 class="product-name">${product.name}</h3>
            <p class="product-category">${product.category}</p>
            <p class="product-description">${product.description || 'No description available'}</p>
            <p class="product-price">$${parseFloat(product.price).toFixed(2)}</p>
            <p class="product-stock">${stockStatus}</p>
            <div class="product-actions">
                <button class="product-btn" onclick="addToCart(${product.id})">Add to Cart</button>
                <button class="product-btn" onclick="addToWishlist(${product.id})">❤️ Wishlist</button>
            </div>
        </div>
    `;

    return card;
}

// ===== Filter & Search =====
function filterAndSearch() {
    const searchTerm = searchInput.value.toLowerCase();
    const selectedCategory = categoryFilter.value;

    const filtered = allProducts.filter(product => {
        const matchesSearch = 
            product.name.toLowerCase().includes(searchTerm) ||
            product.description?.toLowerCase().includes(searchTerm) ||
            product.category.toLowerCase().includes(searchTerm);

        const matchesCategory = selectedCategory === '' || product.category === selectedCategory;

        return matchesSearch && matchesCategory;
    });

    displayProducts(filtered);
}

// ===== Auth Helpers =====
function getAuthToken() {
    return localStorage.getItem('jwtToken');
}

function setAuthToken(token) {
    localStorage.setItem('jwtToken', token);
}

function removeAuthToken() {
    localStorage.removeItem('jwtToken');
}

function setUserInfo(user) {
    localStorage.setItem('userInfo', JSON.stringify(user));
}

function getUserInfo() {
    const raw = localStorage.getItem('userInfo');
    return raw ? JSON.parse(raw) : null;
}

function removeUserInfo() {
    localStorage.removeItem('userInfo');
}

function getAuthHeaders(extra = {}) {
    const token = getAuthToken();
    const headers = Object.assign({}, extra);
    if (token) headers['Authorization'] = `Bearer ${token}`;
    return headers;
}

function updateAuthUI() {
    const authContainer = document.querySelector('.auth-buttons');
    const token = getAuthToken();
    if (token) {
        const user = getUserInfo();
        const displayName = user?.username || 'Account';
        authContainer.innerHTML = `
            <button class="btn" id="accountBtn"><a href="profile.html">${displayName} Profile</a></button>
            <button class="btn" id="logoutBtn">Logout</button>
        `;
        const logoutBtn = document.getElementById('logoutBtn');
        logoutBtn.addEventListener('click', () => {
            removeAuthToken();
            removeUserInfo();
            updateAuthUI();
        });
    } else {
        authContainer.innerHTML = `
            <button class="btn btn-login" id="loginBtn">Login</button>
            <button class="btn btn-register" id="registerBtn">Register</button>
        `;
        // re-hook modal buttons
        document.getElementById('loginBtn').addEventListener('click', openLoginModal);
        document.getElementById('registerBtn').addEventListener('click', openRegisterModal);
    }
}

async function handleLoginSubmit(e) {
    e.preventDefault();
    const username = document.getElementById('loginUsername').value.trim();
    const password = document.getElementById('loginPassword').value;
    try {
        const res = await fetch(`${API_BASE_URL}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        if (!res.ok) {
            const err = await res.text();
            throw new Error(err || 'Login failed');
        }
        const data = await res.json();
        if (data.token) {
            setAuthToken(data.token);
            setUserInfo({ id: data.id, username: data.username, email: data.email, roles: data.roles });
            closeLoginModal();
            loginForm.reset();
            updateAuthUI();
            alert('Login successful');
        } else {
            throw new Error('No token returned');
        }
    } catch (err) {
        console.error('Login error:', err);
        alert('Login failed: ' + (err.message || err));
    }
}

async function handleRegisterSubmit(e) {
    e.preventDefault();
    const username = document.getElementById('registerUsername').value.trim();
    const email = document.getElementById('registerEmail').value.trim();
    const password = document.getElementById('registerPassword').value;
    const confirm = document.getElementById('registerConfirmPassword').value;
    const roles = document.getElementById('registerRole').value;
    if (password !== confirm) {
        alert('Passwords do not match');
        return;
    }
    try {
        const res = await fetch(`${API_BASE_URL}/auth/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, email, password, roles })
        });
        if (!res.ok) {
            const err = await res.text();
            throw new Error(err || 'Registration failed');
        }
        // Auto-login after successful registration
        const loginRes = await fetch(`${API_BASE_URL}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        if (loginRes.ok) {
            const loginData = await loginRes.json();
            if (loginData.token) {
                setAuthToken(loginData.token);
                setUserInfo({ id: loginData.id, username: loginData.username, email: loginData.email, roles: loginData.roles });
                updateAuthUI();
            }
        }
        closeRegisterModal();
        registerForm.reset();
        alert('Registration successful');
    } catch (err) {
        console.error('Registration error:', err);
        alert('Registration failed: ' + (err.message || err));
    }
}

// ===== Cart & Wishlist Implementation =====
async function addToCart(productId) {
    const user = getUserInfo();
    if (!user) {
        openLoginModal();
        return;
    }
    try {
        const res = await fetch(`${API_BASE_URL}/cart?userId=${user.id}`, {
            method: 'POST',
            headers: getAuthHeaders({ 'Content-Type': 'application/json' }),
            body: JSON.stringify([{ productId: productId, quantity: 1 }])
        });
        if (!res.ok) throw new Error('Failed to add to cart');
        alert('Added to cart');
    } catch (err) {
        console.error('Add to cart error:', err);
        alert('Add to cart failed: ' + (err.message || err));
    }
}

async function addToWishlist(productId) {
    const user = getUserInfo();
    if (!user) {
        openLoginModal();
        return;
    }
    try {
        const res = await fetch(`${API_BASE_URL}/wishlist?userId=${user.id}`, {
            method: 'POST',
            headers: getAuthHeaders({ 'Content-Type': 'application/json' }),
            body: JSON.stringify([productId])
        });
        if (!res.ok) throw new Error('Failed to add to wishlist');
        alert('Added to wishlist');
    } catch (err) {
        console.error('Add to wishlist error:', err);
        alert('Add to wishlist failed: ' + (err.message || err));
    }
}

// ===== Event Listeners =====
loginBtn.addEventListener('click', openLoginModal);
registerBtn.addEventListener('click', openRegisterModal);
loginClose.addEventListener('click', closeLoginModal);
registerClose.addEventListener('click', closeRegisterModal);
loginForm.addEventListener('submit', handleLoginSubmit);
registerForm.addEventListener('submit', handleRegisterSubmit);
searchInput.addEventListener('input', filterAndSearch);
categoryFilter.addEventListener('change', filterAndSearch);
// ===== End of File =====