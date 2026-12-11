// Calendário: partidas por rodada e por time
const grade = document.getElementById('grade-jogos');
const barraRodadas = document.getElementById('rodadas');
const filtroTime = document.getElementById('filtro-time');

let partidas = [];
let times = [];
let rodadaSelecionada = null; // null = todas

function desenharRodadas() {
  const numeros = [...new Set(partidas.map(p => p.rodada))].sort((a, b) => a - b);

  barraRodadas.innerHTML =
    `<button type="button" data-rodada="" class="${rodadaSelecionada === null ? 'ativa' : ''}">Todas</button>` +
    numeros.map(n =>
      `<button type="button" data-rodada="${n}" class="${n === rodadaSelecionada ? 'ativa' : ''}">${n}ª</button>`
    ).join('');
}

function desenharJogos() {
  const timeId = filtroTime.value ? Number(filtroTime.value) : null;

  const filtradas = partidas.filter(p =>
    (rodadaSelecionada === null || p.rodada === rodadaSelecionada) &&
    (!timeId || p.idTimeMandante === timeId || p.idTimeVisitante === timeId)
  );

  grade.innerHTML = filtradas.length
    ? filtradas.map(p => cardJogo(p, times)).join('')
    : '<p class="vazio">Nenhuma partida encontrada.</p>';
}

barraRodadas.addEventListener('click', e => {
  const botao = e.target.closest('button');
  if (!botao) return;
  rodadaSelecionada = botao.dataset.rodada ? Number(botao.dataset.rodada) : null;
  desenharRodadas();
  desenharJogos();
});

filtroTime.addEventListener('change', () => {
  // Ao escolher um time, mostra todos os jogos dele
  if (filtroTime.value) rodadaSelecionada = null;
  desenharRodadas();
  desenharJogos();
});

async function carregar() {
  try {
    [partidas, times] = await Promise.all([api('/api/partidas'), carregarTimes()]);

    times.forEach(t => filtroTime.insertAdjacentHTML('beforeend',
      `<option value="${t.id}">${esc(t.nome)}</option>`));

    if (!partidas.length) {
      grade.innerHTML = '<p class="vazio">O calendário ainda não foi gerado.</p>';
      return;
    }

    const timeParam = parametro('time');
    const rodadaParam = parametro('rodada');

    if (timeParam) {
      filtroTime.value = timeParam;
      rodadaSelecionada = null;
    } else if (rodadaParam) {
      rodadaSelecionada = Number(rodadaParam);
    } else {
      rodadaSelecionada = rodadaAtual(partidas);
    }

    desenharRodadas();
    desenharJogos();
  } catch (e) {
    grade.innerHTML = blocoErro(e);
  }
}

carregar();
