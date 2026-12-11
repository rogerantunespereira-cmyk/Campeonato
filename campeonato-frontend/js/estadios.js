// Estádios: não existe rota própria, então monto a lista
// a partir dos times (cada um tem o seu estádio) e das partidas.
async function carregar() {
  const grade = document.getElementById('grade-estadios');
  try {
    const [times, partidas] = await Promise.all([
      carregarTimes(),
      api('/api/partidas').catch(() => [])
    ]);

    const estadios = new Map();

    times.forEach(t => {
      if (!t.estadio || !t.estadio.nomeEstadio) return;
      estadios.set(t.estadio.nomeEstadio, {
        nome: t.estadio.nomeEstadio,
        cidade: t.estadio.cidade,
        capacidade: t.estadio.capacidade,
        time: t,
        jogos: 0
      });
    });

    // Completa com o que vem das partidas (o estádio é sempre o do mandante)
    partidas.forEach(p => {
      if (!p.estadio) return;
      if (!estadios.has(p.estadio)) {
        const mandante = times.find(t => t.id === p.idTimeMandante);
        estadios.set(p.estadio, { nome: p.estadio, time: mandante, jogos: 0 });
      }
      estadios.get(p.estadio).jogos++;
    });

    if (!estadios.size) {
      grade.innerHTML = '<p class="vazio">Nenhum estádio cadastrado ainda.</p>';
      return;
    }

    grade.innerHTML = [...estadios.values()].map(e => {
      const linhas = [
        e.cidade,
        e.capacidade ? `Capacidade: ${Number(e.capacidade).toLocaleString('pt-BR')} lugares` : null,
        e.time ? `Casa do ${e.time.nome}` : null,
        e.jogos ? `${e.jogos} ${e.jogos === 1 ? 'jogo' : 'jogos'} no campeonato` : null
      ].filter(Boolean);

      return `
        <div class="card-estadio">
          ${e.time ? escudo(e.time.sigla, e.time.nome) : ''}
          <strong>${esc(e.nome)}</strong>
          ${linhas.map(l => `<span>${esc(l)}</span>`).join('')}
        </div>`;
    }).join('');
  } catch (e) {
    grade.innerHTML = blocoErro(e);
  }
}

carregar();
