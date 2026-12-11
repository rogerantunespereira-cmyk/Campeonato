// Página inicial: artilheiros, tabela resumida e últimas notícias

async function carregarArtilheiros() {
  const lista = document.getElementById('lista-artilheiros');
  try {
    const artilheiros = (await api('/api/artilheiros')).slice(0, 5);

    if (!artilheiros.length) {
      lista.innerHTML = '<li class="vazio" style="border:none">Nenhum gol marcado ainda.</li>';
      return;
    }

    lista.innerHTML = artilheiros.map(a => `
      <li data-pos="${a.posicao}">
        <span>
          <a href="jogadores.html?jogador=${a.idJogador}" style="color:inherit;text-decoration:none">${esc(a.nomeJogador)}</a>
          <span class="time-mini">${esc(a.siglaTime)}</span>
        </span>
        <span>${a.gols} ${a.gols === 1 ? 'gol' : 'gols'}</span>
      </li>`).join('');
  } catch (e) {
    lista.innerHTML = `<li style="border:none">${blocoErro(e)}</li>`;
  }
}

async function carregarTabela() {
  const corpo = document.getElementById('tabela-resumo');
  try {
    const [tabela, usuario] = await Promise.all([api('/api/classificacao'), usuarioAtual()]);
    const favorito = usuario ? usuario.timeFavoritoId : null;

    corpo.innerHTML = tabela.map(t => `
      <tr class="${t.idTime === favorito ? 'favorito' : ''}">
        <td>${t.posicao}</td>
        <td><span class="time-cel">${escudo(t.sigla, t.nomeTime)} ${esc(t.sigla)}</span></td>
        <td>${t.pontos}</td>
      </tr>`).join('');
  } catch (e) {
    corpo.innerHTML = `<tr><td colspan="3">${blocoErro(e)}</td></tr>`;
  }
}

async function carregarNoticias() {
  const caixa = document.getElementById('caixa-noticias');
  try {
    const noticias = (await api('/api/noticias')).slice(0, 3);

    if (!noticias.length) {
      caixa.innerHTML = '<p class="vazio">Nenhuma notícia publicada.</p>';
      return;
    }

    caixa.innerHTML = noticias.map(n => `
      <a class="mini-noticia" href="noticias.html?id=${n.id}">
        ${esc(n.titulo)}
        <small>${formatarData(n.dataPublicacao)}</small>
      </a>`).join('') +
      '<a class="ver-mais" href="noticias.html">todas as notícias →</a>';
  } catch (e) {
    caixa.innerHTML = blocoErro(e);
  }
}

carregarArtilheiros();
carregarTabela();
carregarNoticias();
