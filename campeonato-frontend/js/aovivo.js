// Ao vivo: mostra a partida em andamento ou, se não houver, a próxima
const destaque = document.getElementById('destaque');
const tituloOutros = document.getElementById('titulo-outros');
const outros = document.getElementById('outros-jogos');

function blocoDestaque(p, times, aoVivo) {
  const mandante = times.find(t => t.id === p.idTimeMandante) || {};
  const visitante = times.find(t => t.id === p.idTimeVisitante) || {};
  const placar = p.golsMandante !== null && p.golsMandante !== undefined
    ? `${p.golsMandante} x ${p.golsVisitante}`
    : 'vs.';

  return `
    <div class="rotulo-rodada">
      ${aoVivo ? '<span class="ponto-vivo"></span>AO VIVO' : 'Próximo jogo'} · Rodada ${p.rodada}
    </div>
    <div class="confronto">
      <div class="lado">${escudo(mandante.sigla, p.timeMandante)}<span>${esc(p.timeMandante)}</span></div>
      <div class="placar">${placar}</div>
      <div class="lado">${escudo(visitante.sigla, p.timeVisitante)}<span>${esc(p.timeVisitante)}</span></div>
    </div>
    <div style="color:var(--lima-claro);font-size:.9rem">
      ${formatarDataHora(p.dataHora)}${p.estadio ? ' · ' + esc(p.estadio) : ''}
    </div>`;
}

async function carregar() {
  try {
    const [partidas, times] = await Promise.all([api('/api/partidas'), carregarTimes()]);

    if (!partidas.length) {
      destaque.innerHTML = '<p class="vazio">O calendário ainda não foi gerado.</p>';
      return;
    }

    const emAndamento = partidas.filter(p => p.status === 'EM_ANDAMENTO');

    if (emAndamento.length) {
      destaque.innerHTML = blocoDestaque(emAndamento[0], times, true);
      const resto = emAndamento.slice(1);
      if (resto.length) {
        tituloOutros.textContent = 'Outros jogos acontecendo agora';
        tituloOutros.classList.remove('escondido');
        outros.innerHTML = resto.map(p => cardJogo(p, times)).join('');
      }
      return;
    }

    const agendadas = partidas
      .filter(p => p.status === 'AGENDADA')
      .sort((a, b) => (paraData(a.dataHora) || 0) - (paraData(b.dataHora) || 0));

    if (!agendadas.length) {
      destaque.innerHTML = '<p class="vazio">O campeonato terminou. Confira a tabela final.</p>' +
        '<a class="botao" style="width:auto" href="tabela.html">ver tabela</a>';
      return;
    }

    const proximo = agendadas[0];
    destaque.innerHTML =
      '<p class="vazio" style="padding:0">Nenhuma partida acontecendo agora.</p>' +
      blocoDestaque(proximo, times, false);

    const mesmaRodada = agendadas.filter(p => p.rodada === proximo.rodada && p.id !== proximo.id);
    if (mesmaRodada.length) {
      tituloOutros.textContent = `Também na ${proximo.rodada}ª rodada`;
      tituloOutros.classList.remove('escondido');
      outros.innerHTML = mesmaRodada.map(p => cardJogo(p, times)).join('');
    }
  } catch (e) {
    destaque.innerHTML = blocoErro(e);
  }
}

carregar();
// Atualiza sozinho a cada 30 segundos
setInterval(carregar, 30000);
