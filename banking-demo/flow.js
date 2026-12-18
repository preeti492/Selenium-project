// Front-end demo flow only. This does not authenticate users or move money.
const loginForm = document.getElementById('loginForm');
if (loginForm) {
  loginForm.addEventListener('submit', (event) => {
    event.preventDefault();
    const form = new FormData(loginForm);
    sessionStorage.setItem('demoUser', JSON.stringify({
      name: form.get('name'), email: form.get('email'), mobile: form.get('mobile')
    }));
    window.location.href = 'transfer.html';
  });
}

const transferForm = document.getElementById('transferForm');
if (transferForm) {
  transferForm.addEventListener('submit', (event) => {
    event.preventDefault();
    const form = new FormData(transferForm);
    sessionStorage.setItem('demoTransaction', JSON.stringify({
      recipient: form.get('recipient'), account: form.get('account'),
      ifsc: form.get('ifsc'), amount: form.get('amount'), note: form.get('note')
    }));
    window.location.href = 'confirmation.html';
  });
}

if (document.getElementById('receiptName')) {
  const user = JSON.parse(sessionStorage.getItem('demoUser') || '{}');
  const transaction = JSON.parse(sessionStorage.getItem('demoTransaction') || '{}');
  const values = {
    receiptName: user.name, receiptEmail: user.email, receiptMobile: user.mobile,
    receiptRecipient: transaction.recipient,
    receiptAccount: transaction.account ? `••••${transaction.account.slice(-4)}` : '',
    receiptIfsc: transaction.ifsc, receiptAmount: transaction.amount ? `₹${Number(transaction.amount).toFixed(2)}` : '',
    receiptNote: transaction.note || '—',
    receiptReference: `DB-${Date.now().toString().slice(-8)}`
  };
  Object.entries(values).forEach(([id, value]) => {
    const element = document.getElementById(id);
    if (element) element.textContent = value || '—';
  });
}

const signOut = document.getElementById('signOut');
if (signOut) signOut.addEventListener('click', () => sessionStorage.clear());
