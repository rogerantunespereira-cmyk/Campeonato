// =========================================================
// Comunicação com o back-end (Spring Boot)
// =========================================================

// Vazio = mesma origem do Spring (front dentro de src/main/resources/static).
// Se for abrir o front por outro servidor, troque por 'http://localhost:8080'
// e libere CORS com credenciais no back-end.
const API_BASE = '';

class ErroApi extends Error {
  constructor(status, mensagem) {
    super(mensagem);
    this.status = status;
  }
}

function mensagemPadrao(status) {
  if (status === 0) return 'Não foi possível conectar ao servidor. Verifique se o back-end está rodando.';
  if (status === 401) return 'Você precisa entrar na sua conta.';
  if (status === 403) return 'Você não tem permissão para fazer isso.';
  if (status === 404) return 'Não encontrado.';
  if (status === 409) return 'Operação não permitida no estado atual.';
  if (status >= 500) return 'Erro no servidor. Tente novamente.';
  return 'Não foi possível concluir a operação.';
}

// O Spring exige o token CSRF em todo POST, PUT, PATCH e DELETE.
// Busco um token novo antes de cada alteração, assim ele nunca fica velho
// depois de login ou logout.
async function obterTokenCsrf() {
  const resposta = await fetch(API_BASE + '/api/auth/csrf', {
    credentials: 'include',
    headers: { Accept: 'application/json' }
  });
  const dados = await resposta.json();
  return dados.token;
}

async function api(caminho, opcoes = {}) {
  const metodo = (opcoes.method || 'GET').toUpperCase();
  const headers = { Accept: 'application/json' };

  const config = { method: metodo, headers, credentials: 'include' };

  if (opcoes.body !== undefined) {
    headers['Content-Type'] = 'application/json';
    config.body = JSON.stringify(opcoes.body);
  }

  let resposta;
  try {
    if (metodo !== 'GET') {
      headers['X-XSRF-TOKEN'] = await obterTokenCsrf();
    }
    resposta = await fetch(API_BASE + caminho, config);
  } catch (e) {
    throw new ErroApi(0, mensagemPadrao(0));
  }

  if (resposta.status === 204) return null;

  const texto = await resposta.text();
  let dados = null;
  if (texto) {
    try { dados = JSON.parse(texto); } catch { dados = texto; }
  }

  if (!resposta.ok) {
    const msg = dados && typeof dados === 'object' && dados.erro
      ? dados.erro
      : mensagemPadrao(resposta.status);
    throw new ErroApi(resposta.status, msg);
  }

  return dados;
}

// =========================================================
// Usuário logado
// =========================================================
// Guardo a promessa para o topo e a página não pedirem /me duas vezes.
let usuarioPromessa;

function usuarioAtual(forcar = false) {
  if (!usuarioPromessa || forcar) {
    usuarioPromessa = api('/api/usuarios/me').catch(() => null);
  }
  return usuarioPromessa;
}

function ehAdmin(usuario) {
  return !!usuario && String(usuario.perfil).toUpperCase() === 'ADMIN';
}

async function exigirLogin() {
  const usuario = await usuarioAtual();
  if (!usuario) {
    const volta = encodeURIComponent(location.pathname.split('/').pop() + location.search);
    location.href = 'index.html?voltar=' + volta;
    return null;
  }
  return usuario;
}

async function sair() {
  try { await api('/api/auth/logout', { method: 'POST' }); } catch (e) { /* segue mesmo assim */ }
  usuarioPromessa = null;
  location.href = 'index.html';
}

// =========================================================
// Times
// =========================================================
// /api/times devolve a entidade Time. Se ela falhar (erro de serialização
// do Hibernate), uso a classificação, que é um DTO e sempre funciona.
let timesPromessa;

function carregarTimes() {
  if (!timesPromessa) {
    timesPromessa = buscarTimes().catch(e => {
      timesPromessa = null;
      throw e;
    });
  }
  return timesPromessa;
}

async function buscarTimes() {
  try {
    const times = await api('/api/times');
    return times.map(t => ({
      id: t.id,
      nome: t.nome,
      sigla: t.sigla,
      cidade: t.cidade,
      estadio: t.estadio || null,
      tecnico: t.tecnico || null
    }));
  } catch (e) {
    const tabela = await api('/api/classificacao');
    return tabela.map(c => ({
      id: c.idTime,
      nome: c.nomeTime,
      sigla: c.sigla,
      cidade: null,
      estadio: null,
      tecnico: null
    })).sort((a, b) => a.nome.localeCompare(b.nome));
  }
}

// =========================================================
// Utilidades
// =========================================================
function esc(valor) {
  if (valor === null || valor === undefined) return '';
  return String(valor)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

function parametro(nome) {
  return new URLSearchParams(location.search).get(nome);
}

// Aceita "2026-12-14T16:00:00" ou [2026, 12, 14, 16, 0]
function paraData(valor) {
  if (!valor) return null;
  if (Array.isArray(valor)) {
    const [a, m, d, h = 0, min = 0] = valor;
    return new Date(a, m - 1, d, h, min);
  }
  // datas sem hora ("2000-05-10") viram meia-noite local
  if (/^\d{4}-\d{2}-\d{2}$/.test(valor)) {
    const [a, m, d] = valor.split('-').map(Number);
    return new Date(a, m - 1, d);
  }
  const data = new Date(valor);
  return isNaN(data) ? null : data;
}

const DIAS = ['dom', 'seg', 'ter', 'qua', 'qui', 'sex', 'sáb'];

function formatarDataHora(valor) {
  const d = paraData(valor);
  if (!d) return '';
  const dia = String(d.getDate()).padStart(2, '0');
  const mes = String(d.getMonth() + 1).padStart(2, '0');
  const hora = String(d.getHours()).padStart(2, '0');
  const min = String(d.getMinutes()).padStart(2, '0');
  return `${DIAS[d.getDay()]}, ${dia}/${mes} às ${hora}h${min === '00' ? '' : min}`;
}

function formatarData(valor) {
  const d = paraData(valor);
  if (!d) return '';
  return d.toLocaleDateString('pt-BR');
}

function calcularIdade(valor) {
  const nasc = paraData(valor);
  if (!nasc) return null;
  const hoje = new Date();
  let idade = hoje.getFullYear() - nasc.getFullYear();
  const m = hoje.getMonth() - nasc.getMonth();
  if (m < 0 || (m === 0 && hoje.getDate() < nasc.getDate())) idade--;
  return idade;
}

// Valor para <input type="datetime-local">
function paraInputDataHora(valor) {
  const d = paraData(valor);
  if (!d) return '';
  const p = n => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}T${p(d.getHours())}:${p(d.getMinutes())}`;
}

function paraInputData(valor) {
  const d = paraData(valor);
  if (!d) return '';
  const p = n => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())}`;
}

// Escudos ficam em fotos/<sigla>.png (cor.png, fla.png...).
// Se a imagem não existir, aparece um círculo com a sigla.
function escudo(sigla, nome, classe = 'escudo') {
  const s = (sigla || '').toLowerCase();
  if (!s) return `<span class="escudo-sigla">?</span>`;
  return `<img class="${classe}" src="fotos/${esc(s)}.png" alt="${esc(nome || sigla)}"
            data-sigla="${esc(sigla)}" onerror="trocarEscudo(this)">`;
}

function trocarEscudo(img) {
  const span = document.createElement('span');
  span.className = 'escudo-sigla';
  span.textContent = img.dataset.sigla || '?';
  span.title = img.alt;
  img.replaceWith(span);
}

function nomeStatus(status) {
  const nomes = {
    AGENDADA: 'Agendada',
    EM_ANDAMENTO: 'Ao vivo',
    FINALIZADA: 'Encerrada'
  };
  return nomes[status] || status || '';
}

function mostrarMensagem(elemento, texto, tipo = 'erro') {
  if (!elemento) return;
  elemento.className = 'mensagem ' + tipo;
  elemento.textContent = texto;
  elemento.classList.remove('escondido');
}

function esconderMensagem(elemento) {
  if (elemento) elemento.classList.add('escondido');
}

// Card de partida usado em jogos e ao vivo.
// A partida só traz id e nome dos times; a sigla (para o escudo) vem da lista de times.
function cardJogo(p, times) {
  const mandante = times.find(t => t.id === p.idTimeMandante) || { nome: p.timeMandante };
  const visitante = times.find(t => t.id === p.idTimeVisitante) || { nome: p.timeVisitante };
  const temPlacar = p.golsMandante !== null && p.golsMandante !== undefined;

  return `
    <div class="card-jogo">
      <span class="rotulo-rodada">Rodada ${p.rodada}</span>
      <div class="confronto">
        <div class="lado">${escudo(mandante.sigla, p.timeMandante)}<span>${esc(p.timeMandante)}</span></div>
        <div class="placar ${temPlacar ? '' : 'vs'}">
          ${temPlacar ? `${p.golsMandante} x ${p.golsVisitante}` : 'vs.'}
        </div>
        <div class="lado">${escudo(visitante.sigla, p.timeVisitante)}<span>${esc(p.timeVisitante)}</span></div>
      </div>
      <div class="info-jogo">
        <span>${formatarDataHora(p.dataHora)}</span>
        <span>${esc(p.estadio || '')}</span>
        <span class="status ${esc(p.status)}">${nomeStatus(p.status)}</span>
      </div>
    </div>`;
}

// Primeira rodada que ainda tem jogo por acontecer
function rodadaAtual(partidas) {
  const pendente = partidas.find(p => p.status !== 'FINALIZADA');
  if (pendente) return pendente.rodada;
  return partidas.length ? Math.max(...partidas.map(p => p.rodada)) : 1;
}

function blocoErro(e) {
  return `<div class="erro-carga">${esc(e.message || 'Erro ao carregar.')}</div>`;
}
