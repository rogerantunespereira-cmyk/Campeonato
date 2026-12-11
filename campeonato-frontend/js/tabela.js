// Classificação completa e artilharia
async function carregarClassificacao() {
  const corpo = document.getElementById('corpo-tabela');
  try {
    const [tabela, usuario] = await Promise.all([api('/api/classificacao'), usuarioAtual()]);
    const favorito = usuario ? usuario.timeFavoritoId : null;

    corpo.innerHTML = tabela.map(t => `
      <tr class="${t.idTime === favorito ? 'favorito' : ''}">
        <td>${t.posicao}</td>
        <td><a class="time-cel" href="jogadores.html?time=${t.idTime}" style="text-decoration:none">
          ${escudo(t.sigla, t.nomeTime)} ${esc(t.nomeTime)}</a></td>
        <td class="num">${t.jogos}</td>
        <td class="num">${t.vitorias}</td>
        <td class="num">${t.empates}</td>
        <td class="num">${t.derrotas}</td>
        <td class="num">${t.golsPro}</td>
        <td class="num">${t.golsContra}</td>
        <td class="num">${t.saldoGols > 0 ? '+' : ''}${t.saldoGols}</td>
        <td>${t.pontos}</td>
      </tr>`).join('');
  } catch (e) {
    corpo.innerHTML = `<tr><td colspan="10">${blocoErro(e)}</td></tr>`;
  }
}

async function carregarArtilharia() {
  const corpo = document.getElementById('corpo-artilharia');
  try {
    const artilheiros = await api('/api/artilheiros');

    if (!artilheiros.length) {
      corpo.innerHTML = '<tr><td colspan="4" class="vazio">Nenhum gol marcado ainda.</td></tr>';
      return;
    }

    corpo.innerHTML = artilheiros.map(a => `
      <tr>
        <td>${a.posicao}</td>
        <td><a href="jogadores.html?jogador=${a.idJogador}" style="text-decoration:none">${esc(a.nomeJogador)}</a></td>
        <td><span class="time-cel">${escudo(a.siglaTime, a.nomeTime)} ${esc(a.siglaTime)}</span></td>
        <td>${a.gols}</td>
      </tr>`).join('');
  } catch (e) {
    corpo.innerHTML = `<tr><td colspan="4">${blocoErro(e)}</td></tr>`;
  }
}

carregarClassificacao();
carregarArtilharia();
