// Notícias publicadas (lista ou uma só com ?id=)
const lista = document.getElementById('lista-noticias');

function urlSegura(url) {
  return /^https?:\/\//i.test(url || '') ? url : null;
}

function blocoNoticia(n, aberta) {
  const imagem = urlSegura(n.imagemUrl);
  const fonte = urlSegura(n.fonteUrl);
  const time = n.timeRelacionado;

  return `
    <article class="texto" id="noticia-${n.id}">
      ${imagem ? `<img class="capa" src="${esc(imagem)}" alt="" onerror="this.remove()">` : ''}
      <div class="corpo-noticia">
        <h3>${esc(n.titulo)}</h3>
        <div class="meta">
          ${formatarData(n.dataPublicacao)}${time && time.nome ? ' · ' + esc(time.nome) : ''}
        </div>
        ${n.resumo ? `<p><b>${esc(n.resumo)}</b></p>` : ''}
        <div class="conteudo ${aberta ? '' : 'escondido'}"><p>${esc(n.conteudo)}</p></div>
        <div class="acoes-noticia">
          ${aberta ? '' : `<button type="button" data-abrir="${n.id}">ler notícia completa</button>`}
          ${fonte ? `<a href="${esc(fonte)}" target="_blank" rel="noopener">fonte</a>` : ''}
        </div>
      </div>
    </article>`;
}

lista.addEventListener('click', e => {
  const botao = e.target.closest('[data-abrir]');
  if (!botao) return;
  const artigo = document.getElementById('noticia-' + botao.dataset.abrir);
  artigo.querySelector('.conteudo').classList.remove('escondido');
  botao.remove();
});

async function carregar() {
  const id = parametro('id');
  try {
    if (id) {
      const noticia = await api('/api/noticias/' + encodeURIComponent(id));
      document.title = noticia.titulo;
      document.getElementById('titulo').textContent = 'notícia';
      document.getElementById('link-voltar').href = 'noticias.html';
      document.getElementById('link-voltar').textContent = 'ver todas as notícias';
      lista.innerHTML = blocoNoticia(noticia, true);
      return;
    }

    const noticias = await api('/api/noticias');
    lista.innerHTML = noticias.length
      ? noticias.map(n => blocoNoticia(n, false)).join('')
      : '<p class="vazio">Nenhuma notícia publicada ainda.</p>';
  } catch (e) {
    lista.innerHTML = e.status === 404
      ? '<p class="vazio">Notícia não encontrada.</p>'
      : blocoErro(e);
  }
}

carregar();
