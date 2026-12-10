// Envía el formulario al cambiar un select marcado con data-autosubmit
document.addEventListener('change', function (e) {
  if (e.target.matches('[data-autosubmit]')) {
    e.target.form.submit();
  }
});

// Cierra el menú de usuario al hacer clic fuera de él
document.addEventListener('click', function (e) {
  document.querySelectorAll('details.user-menu[open]').forEach(function (menu) {
    if (!menu.contains(e.target)) {
      menu.removeAttribute('open');
    }
  });
});

// Oculta los mensajes de éxito después de unos segundos
setTimeout(function () {
  document.querySelectorAll('.alert-success[data-autohide]').forEach(function (a) {
    a.style.transition = 'opacity .4s';
    a.style.opacity = '0';
    setTimeout(function () { a.remove(); }, 400);
  });
}, 5000);
