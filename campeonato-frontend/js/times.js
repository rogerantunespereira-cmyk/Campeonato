// Lista os clubes do campeonato
async function carregar() {
  const grade = document.getElementById('grade-times');
  try {
    const times = await carregarTimes();

    if (!times.length) {
      grade.innerHTML = '<p class="vazio">Nenhum time cadastrado.</p>';
      return;
    }

    grade.innerHTML = times.map(t => {
      const detalhes = [
        t.cidade,
        t.estadio && t.estadio.nomeEstadio,
        t.tecnico && t.tecnico.nome ? 'Téc. ' + t.tecnico.nome : null
      ].filter(Boolean);

      return `
        <div class="card-time">
          <a href="jogadores.html?time=${t.id}" style="display:contents">
            ${escudo(t.sigla, t.nome)}
            <strong>${esc(t.nome)}</strong>
          </a>
          ${detalhes.map(d => `<span>${esc(d)}</span>`).join('')}
          <div class="acoes-time">
            <a href="jogadores.html?time=${t.id}">elenco</a>
            <a href="jogos.html?time=${t.id}">jogos</a>
          </div>
        </div>`;
    }).join('');
  } catch (e) {
    grade.innerHTML = blocoErro(e);
  }
}

carregar();
