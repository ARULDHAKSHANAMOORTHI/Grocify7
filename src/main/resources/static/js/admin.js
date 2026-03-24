function confirmAction(message) {
    return confirm(message || 'Are you sure?');
}

function updateAgentSelect(orderId) {
    document.getElementById('assignForm_' + orderId).submit();
}
