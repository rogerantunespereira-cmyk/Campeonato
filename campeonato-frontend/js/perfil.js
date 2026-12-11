// Perfil do usuário logado
function desenharDados(u) {
  document.getElementById('dados').innerHTML = `
    <dt>Nome</dt><dd>${esc(u.nome)}</dd>
    <dt>E-mail</dt><dd>${esc(u.email)}</dd>
    <dt>Perfil</dt><dd>${ehAdmin(u) ? 'Administrador' : 'Torcedor'}</dd>
    <dt>Time</dt><dd>${esc(u.timeFavoritoNome || 'nenhum')}</dd>
    <dt>Desde</dt><dd>${formatarData(u.dataCadastro)}</dd>`;
  document.getElementById('link-admin').classList.toggle('escondido', !ehAdmin(u));
}

async function iniciar() {
  const usuario = await exigirLogin();
  if (!usuario) return;

  desenharDados(usuario);
  document.getElementById('campo-nome').value = usuario.nome;

  const selectTime = document.getElementById('campo-time');
  try {
    const times = await carregarTimes();
    times.forEach(t => selectTime.insertAdjacentHTML('beforeend',
      `<option value="${t.id}">${esc(t.nome)}</option>`));
    selectTime.value = usuario.timeFavoritoId || '';
  } catch (e) {
    mostrarMensagem(document.getElementById('msg-time'), 'Não foi possível carregar os times.');
  }
}

document.getElementById('form-nome').addEventListener('submit', async e => {
  e.preventDefault();
  const msg = document.getElementById('msg-nome');
  const nome = document.getElementById('campo-nome').value.trim();
  try {
    const atualizado = await api('/api/usuarios/me', { method: 'PUT', body: { nome } });
    desenharDados(atualizado);
    mostrarMensagem(msg, 'Nome atualizado.', 'ok');
  } catch (erro) {
    mostrarMensagem(msg, erro.message);
  }
});

document.getElementById('form-time').addEventListener('submit', async e => {
  e.preventDefault();
  const msg = document.getElementById('msg-time');
  const valor = document.getElementById('campo-time').value;
  try {
    const atualizado = await api('/api/usuarios/me/time-favorito', {
      method: 'PATCH',
      body: { timeId: valor ? Number(valor) : null }
    });
    desenharDados(atualizado);
    mostrarMensagem(msg, 'Time do coração atualizado.', 'ok');
  } catch (erro) {
    mostrarMensagem(msg, erro.message);
  }
});

document.getElementById('sair-perfil').addEventListener('click', sair);

iniciar();
