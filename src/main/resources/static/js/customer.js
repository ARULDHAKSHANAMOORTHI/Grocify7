function updateTotal() {
    let total = 0;
    document.querySelectorAll('.cart-item-price').forEach(el => {
        total += parseFloat(el.dataset.subtotal || 0);
    });
    const totalEl = document.getElementById('cartTotal');
    if (totalEl) totalEl.textContent = '₹' + total.toFixed(2);
}

document.addEventListener('DOMContentLoaded', function () {
    updateTotal();

    // Quantity decrease button
    document.querySelectorAll('.qty-decrease').forEach(btn => {
        btn.addEventListener('click', function (e) {
            e.preventDefault();
            const itemId = this.dataset.itemId;
            const currentQty = parseInt(this.dataset.currentQty);
            const minQty = parseInt(this.dataset.minQty) || 1;

            if (currentQty > minQty) {
                updateQuantity(itemId, currentQty - 1);
            } else {
                alert('Minimum purchase quantity: ' + minQty);
            }
        });
    });

    // Quantity increase button
    document.querySelectorAll('.qty-increase').forEach(btn => {
        btn.addEventListener('click', function (e) {
            e.preventDefault();
            const itemId = this.dataset.itemId;
            const currentQty = parseInt(this.dataset.currentQty);
            const maxQty = parseInt(this.dataset.maxQty);

            if (currentQty < maxQty) {
                updateQuantity(itemId, currentQty + 1);
            } else {
                alert('Maximum purchase quantity: ' + maxQty);
            }
        });
    });
});

function updateQuantity(itemId, newQty) {
    const form = document.createElement('form');
    form.method = 'POST';
    form.action = '/customer/cart/items/' + itemId + '/update-quantity?quantity=' + newQty;
    document.body.appendChild(form);
    form.submit();
}
