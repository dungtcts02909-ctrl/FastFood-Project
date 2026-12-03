/* Logic giả lập backend bằng localStorage - CHỈ để demo/kiểm tra bộ test. Website thật của bạn sẽ thay thế phần này. */
var LS = window.localStorage;

function getUsers() {
  var raw = LS.getItem('users');
  if (raw) { return JSON.parse(raw); }
  var seed = [
    { fullName: 'Admin', email: 'admin@fastfood.test', password: 'Admin@123', role: 'ADMIN' },
    { fullName: 'Khach Hang', email: 'customer@fastfood.test', password: 'Customer@123', role: 'CUSTOMER' }
  ];
  LS.setItem('users', JSON.stringify(seed));
  return seed;
}
function saveUsers(u) { LS.setItem('users', JSON.stringify(u)); }
function getCats() { return JSON.parse(LS.getItem('cats') || '[]'); }
function saveCats(c) { LS.setItem('cats', JSON.stringify(c)); }

function hideMsg() {
  var m = document.getElementById('message');
  m.style.display = 'none'; m.textContent = ''; m.className = '';
}
/* Thông báo hiện SAU 300ms để mô phỏng xử lý bất đồng bộ -> test bắt buộc phải dùng WebDriverWait. */
function showMsg(text, ok) {
  hideMsg();
  setTimeout(function () {
    var m = document.getElementById('message');
    m.textContent = text; m.className = ok ? 'success' : 'error'; m.style.display = 'block';
  }, 300);
}
var EMAIL_RE = /^[\w.+-]+@[\w-]+(\.[\w-]+)+$/;
var PASS_RE = /^(?=.*[A-Za-z])(?=.*\d).{8,}$/;
