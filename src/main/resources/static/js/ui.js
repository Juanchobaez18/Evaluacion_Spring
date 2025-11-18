(function(){
  // Create modal and toast containers once
  const modalHtml = `
  <div id="app-modal" style="display:none;position:fixed;inset:0;z-index:9999;">
    <div class="modal-backdrop"></div>
    <div class="modal-card">
      <div class="modal-title">Confirmación</div>
      <div class="modal-message"></div>
      <div class="modal-actions">
        <button type="button" class="btn btn-secondary" data-modal-cancel>Cancelar</button>
        <button type="button" class="btn btn-delete" data-modal-ok>Aceptar</button>
      </div>
    </div>
  </div>`;

  const toastHtml = `<div id="toast-container"></div>`;

  function ensureContainers(){
    if(!document.getElementById('app-modal')){
      const wrap = document.createElement('div');
      wrap.innerHTML = modalHtml;
      document.body.appendChild(wrap.firstElementChild);
    }
    if(!document.getElementById('toast-container')){
      const wrap = document.createElement('div');
      wrap.innerHTML = toastHtml;
      document.body.appendChild(wrap.firstElementChild);
    }
  }

  function showModal(message, onConfirm){
    ensureContainers();
    const modal = document.getElementById('app-modal');
    modal.style.display = 'block';
    modal.querySelector('.modal-message').textContent = message || '¿Deseas continuar?';
    const okBtn = modal.querySelector('[data-modal-ok]');
    const cancelBtn = modal.querySelector('[data-modal-cancel]');

    function cleanup(){
      modal.style.display = 'none';
      okBtn.removeEventListener('click', okHandler);
      cancelBtn.removeEventListener('click', cancelHandler);
      modal.removeEventListener('click', backdropHandler);
    }
    function okHandler(){ cleanup(); onConfirm && onConfirm(); }
    function cancelHandler(){ cleanup(); }
    function backdropHandler(e){ if(e.target === modal || e.target.classList.contains('modal-backdrop')) cleanup(); }

    okBtn.addEventListener('click', okHandler);
    cancelBtn.addEventListener('click', cancelHandler);
    modal.addEventListener('click', backdropHandler);
  }

  function showToast(message, type){
    ensureContainers();
    const cont = document.getElementById('toast-container');
    const el = document.createElement('div');
    el.className = `toast ${type||''}`.trim();
    el.textContent = message;
    cont.appendChild(el);
    setTimeout(()=>{ el.classList.add('show'); }, 10);
    setTimeout(()=>{
      el.classList.remove('show');
      setTimeout(()=> cont.removeChild(el), 200);
    }, 2800);
  }

  // Intercept elements with data-confirm
  function bindConfirmations(){
    document.addEventListener('click', function(e){
      const a = e.target.closest('a[data-confirm]');
      if(a){
        e.preventDefault();
        showModal(a.getAttribute('data-confirm'), ()=>{
          window.location.href = a.getAttribute('href');
        });
      }
    });
    document.addEventListener('submit', function(e){
      const form = e.target.closest('form[data-confirm]');
      if(form){
        e.preventDefault();
        showModal(form.getAttribute('data-confirm'), ()=> form.submit());
      }
    });
  }

  // Ripple effect for buttons
  function bindRipples(){
    document.addEventListener('click', function(e){
      const btn = e.target.closest('.btn, .btn-secondary, .btn-edit, .btn-delete');
      if(!btn) return;
      const circle = document.createElement('span');
      const diameter = Math.max(btn.clientWidth, btn.clientHeight);
      const radius = diameter / 2;
      circle.style.width = circle.style.height = `${diameter}px`;
      circle.style.left = `${e.clientX - (btn.getBoundingClientRect().left + radius)}px`;
      circle.style.top = `${e.clientY - (btn.getBoundingClientRect().top + radius)}px`;
      circle.classList.add('ripple');
      const ripple = btn.getElementsByClassName('ripple')[0];
      if (ripple) ripple.remove();
      btn.appendChild(circle);
    });
  }

  function init(){
    ensureContainers();
    bindConfirmations();
    bindRipples();
    // Example: show toast if URL has params
    const url = new URL(window.location.href);
    if(url.searchParams.get('registroExitoso')){
      showToast('Registro exitoso', 'success');
    }
    if(url.searchParams.get('citaGuardada')){
      showToast('Cita creada', 'success');
    }
  }

  document.addEventListener('DOMContentLoaded', init);

  // Expose to window if needed
  window.UIKit = { showToast, showModal };
})();
