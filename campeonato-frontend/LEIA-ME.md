# Front-end do campeonato

HTML, CSS e JavaScript puro, sem framework.

## Onde colocar

Copie **tudo desta pasta** (os .html, `css/`, `js/` e `fotos/`) para:

```
src/main/resources/static/
```

Suba o Spring e abra `http://localhost:8080/`. O Spring serve o front e a API no mesmo endereço, então o login por sessão e o CSRF funcionam sem configuração extra. Não precisa de Live Server.

> Se mesmo assim quiser abrir o front por outro servidor, troque `API_BASE` no começo de `js/api.js` e libere CORS com `allowCredentials(true)` no `SecurityConfig`. Sem isso o navegador não manda o cookie da sessão.

## Ajuste obrigatório no back-end

`/api/times`, `/api/jogadores` e `/api/noticias` devolvem as entidades, que têm relações `LAZY`. O Jackson não consegue serializar o proxy do Hibernate e a rota dá erro 500 (`hibernateLazyInitializer`).

Coloque esta linha acima de `@Entity` em **Time, Jogador, Noticia, Campeonato, Estadio, Tecnico e Partida**:

```java
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
```

Também precisa deste import em cada um:

```java
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
```

Enquanto isso não for feito, a lista de times usa `/api/classificacao` como reserva, mas jogadores e notícias não carregam.

## Como virar administrador

O cadastro sempre cria a conta como `USUARIO`. Para ter acesso à área de admin, crie a conta pelo site e rode no MySQL:

```sql
UPDATE usuarios SET perfil = 'ADMIN' WHERE email = 'seu@email.com';
```

Depois saia e entre de novo.

## Páginas

| Página | O que faz | Rotas usadas |
|---|---|---|
| `index.html` | Login e cadastro | `/api/auth/*`, `/api/times` |
| `corpo.html` | Início: artilheiros, tabela, notícias, podcast | `/api/artilheiros`, `/api/classificacao`, `/api/noticias` |
| `times.html` | Os 5 clubes | `/api/times` |
| `jogadores.html` | Elencos (`?time=ID` ou `?jogador=ID`) | `/api/jogadores` |
| `estadios.html` | Estádios dos times | `/api/times`, `/api/partidas` |
| `jogos.html` | Partidas por rodada e por time | `/api/partidas` |
| `tabela.html` | Classificação completa e artilharia | `/api/classificacao`, `/api/artilheiros` |
| `aovivo.html` | Jogo em andamento, ou o próximo | `/api/partidas` |
| `noticias.html` | Notícias publicadas (`?id=ID` abre uma) | `/api/noticias` |
| `podcast.html` | Estático, sem back-end | — |
| `perfil.html` | Nome, time do coração, sair | `/api/usuarios/me` |
| `admin.html` | Finalizar partidas com gols, jogadores, notícias, campeonato e calendário | rotas de admin |

A busca no topo usa `/api/busca`.

## Escudos

Ficam em `fotos/<sigla>.png` (minúsculo): `cor.png`, `cru.png`, `fla.png`, `jec.png`. **Falta o `pal.png`.** O back-end exige Palmeiras (PAL) e não São Paulo, e o `spfc.png` não é usado. Enquanto o arquivo não existir, aparece um círculo com a sigla.
