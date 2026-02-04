// API Configuration
const API_BASE_URL = 'http://localhost:8080/api';

// DOM Elements
const wishlistGrid = document.getElementById('wishlistGrid');
const cartGrid = document.getElementById('cartGrid');
const addressesGrid = document.getElementById('addressesGrid');
const loading = document.getElementsByClassName('loading');
const error = document.getElementsByClassName('error');
const addAddressBtn = document.getElementById('addAddressBtn');
const addressModal = document.getElementById('addressModal');
const addressClose = document.getElementById('addressClose');
const addressForm = document.getElementById('addressForm');
const getWishlistBtn = document.getElementById('getWishlistBtn');
const getCartBtn = document.getElementById('getCartBtn');
const getAddressesBtn = document.getElementById('getAddressesBtn');
const logoutBtn = document.getElementById('logoutBtn');
const addProductBtn = document.getElementById('addProduct');

let allAddresses = [];
let allProducts = [];

// ===== Initialize =====
document.addEventListener('DOMContentLoaded', function() {
    const user = getUserInfo();
    if (!user) {
        alert('You are not logged in. Redirecting to home page.');
        window.location.replace("index.html");
        return;
    }
//    alert("Welcome, " + user.username + "!"+ " Your role is: " + user.roles);
    document.getElementById('addProduct').style.display = user.roles.includes('ROLE_SELLER') ? 'block' : 'none';
    document.getElementById('profileName').textContent = user.username + "'s Profile";
});

// ===== Modal Functions =====
function openAddAddressModal() {
    addressModal.style.display = 'block';
}
function closeAddAddressModal() {
    addressModal.style.display = 'none';
}
function openAddProductModal() {
    productModal.style.display = 'block';
}
function closeAddProductModal() {
    productModal.style.display = 'none';
}

// Close modals when clicking outside
window.onclick = function(event) {
    if (event.target === addressModal) {
        closeAddAddressModal();
    }
    if (event.target === productModal) {
        closeAddProductModal();
    }
};

// ===== Fetch Wishlist from Backend =====
async function fetchWishlist() {
    const user = getUserInfo();
    loading[0].style.display = 'block';
    error[0].textContent = '';
    error[0].style.display = 'none';
    wishlistGrid.innerHTML = '';

    try {
        const response = await fetch(`${API_BASE_URL}/wishlist?userId=${user.id}`);
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        allProducts = await response.json();
        displayWishlist(allProducts);
    } catch (err) {
        console.error('Error fetching products:', err);
        error[0].textContent = `Failed to load products. Make sure the backend is running on ${API_BASE_URL}`;
        error[0].style.display = 'block';
    } finally {
        loading[0].style.display = 'none';
    }
}
// ===== Display Wishlist =====
function displayWishlist(products) {
    wishlistGrid.innerHTML = '';

    if (products.length === 0) {
        wishlistGrid.innerHTML = '<p style="grid-column: 1/-1; text-align: center; padding: 2rem;">No products found</p>';
        return;
    }

    products.forEach(product => {
        const card = createWishlistCard(product);
        wishlistGrid.appendChild(card);
    });
}

// ===== Create Wishlist Card =====
function createWishlistCard(product) {
    const card = document.createElement('div');
    card.className = 'wishlist-card';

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
                <button class="product-btn" onclick="removeFromWishlist(${product.id})">Remove from Wishlist</button>
            </div>
        </div>
    `;

    return card;
}
// ===== Fetch Cart from Backend =====
async function fetchCart() {
    const user = getUserInfo();
    loading[1].style.display = 'block';
    error[1].textContent = '';
    error[1].style.display = 'none';
    cartGrid.innerHTML = '';

    try {
        const response = await fetch(`${API_BASE_URL}/cart?userId=${user.id}`);
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        allProducts = await response.json();
        displayCart(allProducts);
    } catch (err) {
        console.error('Error fetching products:', err);
        error[1].textContent = `Failed to load products. Make sure the backend is running on ${API_BASE_URL}`;
        error[1].style.display = 'block';
    } finally {
        loading[1].style.display = 'none';
    }
}
// ===== Display Cart =====
function displayCart(products) {
    cartGrid.innerHTML = '';

    if (products.length === 0) {
        cartGrid.innerHTML = '<p style="grid-column: 1/-1; text-align: center; padding: 2rem;">No products found</p>';
        return;
    }

    products.forEach(product => {
        const card = createCartCard(product);
        cartGrid.appendChild(card);
    });
}

// ===== Create Cart Card =====
function createCartCard(product) {
    const card = document.createElement('div');
    card.className = 'cart-card';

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
                <button class="product-btn" onclick="removeFromCart(${product.id})">Remove from Cart</button>
            </div>
        </div>
    `;

    return card;
}

// ===== Fetch Addresses from Backend =====
async function fetchAddresses() {
    const user = getUserInfo();
    loading[2].style.display = 'block';
    error[2].textContent = '';
    error[2].style.display = 'none';
    addressesGrid.innerHTML = '';

    try {
        const response = await fetch(`${API_BASE_URL}/addresses?userId=${user.id}`);
        if (!response.ok) {
            throw new Error(`HTTP error! status: ${response.status}`);
        }
        allAddresses = await response.json();
        displayAddresses(allAddresses);
    } catch (err) {
        console.error('Error fetching addresses:', err);
        error[2].textContent = `Failed to load addresses. Make sure the backend is running on ${API_BASE_URL}`;
        error[2].style.display = 'block';
    } finally {
        loading[2].style.display = 'none';
    }
}

// ===== Display Addresses =====
function displayAddresses(addresses) {
    addressesGrid.innerHTML = '';

    if (addresses.length === 0) {
        addressesGrid.innerHTML = '<p style="grid-column: 1/-1; text-align: center; padding: 2rem;">No addresses found</p>';
        return;
    }

    addresses.forEach(address => {
        const card = createAddressCard(address);
        addressesGrid.appendChild(card);
    });
}

// ===== Create Address Card =====
function createAddressCard(address) {
    const card = document.createElement('div');
    card.className = 'address-card';

    card.innerHTML = `
        <div class="address-info">
            <h3 class="address-name">${address.name}</h3>
            <p class="address-street">${address.street}</p>
            <p class="address-city">${address.city}</p>
            <p class="address-state">${address.state}</p>
            <p class="address-pin">${address.pincode}</p>
            <p class="address-phone">${address.phone}</p>
        </div>
        <div class="address-actions">
            <button class="product-btn" onclick="editAddress(${address.id})">Edit</button>
            <button class="product-btn" onclick="deleteAddress(${address.id})">Delete</button>
        </div>
    `;
    return card;
}

// ===== Auth Helpers =====
function getAuthToken() {
    return localStorage.getItem('jwtToken');
}

function removeAuthToken() {
    localStorage.removeItem('jwtToken');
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

async function handleAddAddressSubmit(e) {
    e.preventDefault();
    const user = getUserInfo();
    const name = document.getElementById('name').value;
    const street = document.getElementById('street').value;
    const city = document.getElementById('city').value;
    const state = document.getElementById('state').value;
    const pincode = document.getElementById('pincode').value;
    const phone = document.getElementById('phone').value;
    
    try {
        const res = await fetch(`${API_BASE_URL}/addresses`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ userId:user.id, name, street, city, state, pincode, phone })
        });
        if (!res.ok) {
            const err = await res.text();
            throw new Error(err || 'Add address failed');
        }
        closeAddAddressModal();
        addressForm.reset();
        fetchAddresses();
        alert('Address added successfully');
    } catch (err) {
        console.error('Add address error:', err);
        alert('Add address failed: ' + (err.message || err));
    }
}
async function handleAddProductSubmit(e) {
    e.preventDefault();
    const user = getUserInfo();
    const name = document.getElementById('productName').value;
    const description = document.getElementById('description').value;
    const category = document.getElementById('category').value;
    const price = document.getElementById('price').value;
    const stockQuantity = document.getElementById('stockQuantity').value;
    const imageUrl = document.getElementById('imageUrl').value;

    try {
        const res = await fetch(`${API_BASE_URL}/products?userId=${user.id}`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({name, description, category, price, stockQuantity, imageUrl })
        });
        if (!res.ok) {
            const err = await res.text();
            throw new Error(err || 'Add product failed');
        }
        closeAddProductModal();
        productForm.reset();
        alert('Product added successfully. Redirecting to home page.');
        window.location.replace("index.html");
    } catch (err) {
        console.error('Add product error:', err);
        alert('Add product failed: ' + (err.message || err));
    }
}

// ===== Cart & Wishlist Implementation =====
async function addToCart(productId) {
    const user = getUserInfo();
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

async function removeFromWishlist(productId) {
    const user = getUserInfo();
    try {
        const res = await fetch(`${API_BASE_URL}/wishlist?userId=${user.id}&productId=${productId}`, {
            method: 'DELETE',
            headers: getAuthHeaders({ 'Content-Type': 'application/json' }),
            body: JSON.stringify([productId])
        });
        if (!res.ok) throw new Error('Failed to remove from wishlist');
        alert('Removed from wishlist');
    } catch (err) {
        console.error('Remove from wishlist error:', err);
        alert('Remove from wishlist failed: ' + (err.message || err));
    }
}
async function removeFromCart(productId) {
    const user = getUserInfo();
    try {
        const res = await fetch(`${API_BASE_URL}/cart?userId=${user.id}&productId=${productId}`, {
            method: 'DELETE',
            headers: getAuthHeaders({ 'Content-Type': 'application/json' }),
            body: JSON.stringify([productId])
        });
        if (!res.ok) throw new Error('Failed to remove from cart');
        alert('Removed from cart');
    } catch (err) {
        console.error('Remove from cart error:', err);
        alert('Remove from cart failed: ' + (err.message || err));
    }
}

async function deleteAddress(addressId) {
    const user = getUserInfo();
    try {
        const res = await fetch(`${API_BASE_URL}/addresses?userId=${user.id}/${addressId}`, {
            method: 'DELETE',
            headers: getAuthHeaders({ 'Content-Type': 'application/json' })
            //body: JSON.stringify([addressId])
        });
        if (!res.ok) throw new Error('Failed to remove from addresses' + res);
        alert('Removed from addresses');
    } catch (err) {
        console.error('Remove from addresses error:', err);
        alert('Remove from addresses failed: ' + (err.message || err));
    }
}

// ===== Event Listeners =====
logoutBtn.addEventListener('click', () => {
            removeAuthToken();
            removeUserInfo();
            window.location.replace("index.html");
        });

addAddressBtn.addEventListener('click', openAddAddressModal);
addressClose.addEventListener('click', closeAddAddressModal);
getWishlistBtn.addEventListener('click', fetchWishlist);
getCartBtn.addEventListener('click', fetchCart);
getAddressesBtn.addEventListener('click', fetchAddresses);
addressForm.addEventListener('submit', handleAddAddressSubmit);
addProductBtn.addEventListener('click', openAddProductModal);
productClose.addEventListener('click', closeAddProductModal);
productForm.addEventListener('submit', handleAddProductSubmit);
// ===== End of File =====