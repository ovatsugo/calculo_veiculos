/* =========================================================
   Locadora — front-end (JavaScript puro, sem bibliotecas)
   Conversa com a API Java em /api/... (web.ServidorWeb).
   Todas as regras de negócio e cálculos ficam no Java;
   aqui só exibimos os dados e enviamos as ações.
   ========================================================= */

const estado = {
  view: "painel",
  resumo: null,
  veiculos: [],
  clientes: [],
  locacoes: [],
  conectado: false,
  f: {
    frota: { q: "", status: "todos", tipo: "todos" },
    clientes: { q: "" },
    locacoes: { q: "", situacao: "todas" },
    devolucao: { q: "" },
  },
  nova: { clienteId: "", placa: "", dias: 3, sim: null },
  sim: { placa: "", dias: 7, res: null, tabela: null },
};

const VIEWS = {
  painel: { titulo: "Painel", eyebrow: "Visão geral da locadora" },
  frota: { titulo: "Frota", eyebrow: "RF01 · RF03 — Cadastro e consulta de veículos" },
  clientes: { titulo: "Clientes", eyebrow: "RF02 — Cadastro de clientes" },
  nova: { titulo: "Nova locação", eyebrow: "RF04 · RF05 — Registro e cálculo da locação" },
  devolucao: { titulo: "Devolução", eyebrow: "RF06 — Devolução e liberação do veículo" },
  locacoes: { titulo: "Locações", eyebrow: "RF07 — Consulta de locações com valor e situação" },
  simulador: { titulo: "Simulador", eyebrow: "RF05 — Cálculo polimórfico (interface Locavel)" },
};

/* ---------------- Utilidades ---------------- */
const $ = (sel, raiz = document) => raiz.querySelector(sel);
const moeda = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });
const brl = (v) => moeda.format(Number(v) || 0);
const fmtData = new Intl.DateTimeFormat("pt-BR", { day: "2-digit", month: "short", hour: "2-digit", minute: "2-digit" });
const dataBR = (iso) => (iso ? fmtData.format(new Date(iso)).replace(".", "") : "—");
const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[c]);
const cpfFmt = (c) => (c && c.length === 11 ? `${c.slice(0, 3)}.${c.slice(3, 6)}.${c.slice(6, 9)}-${c.slice(9)}` : esc(c));
const icon = (id, cls = "") => `<svg class="${cls}"><use href="#i-${id}"/></svg>`;
const norm = (s) => String(s || "").normalize("NFD").replace(/[̀-ͯ]/g, "").toLowerCase();
const iniciais = (nome) => nome.split(/\s+/).filter(Boolean).slice(0, 2).map((p) => p[0]).join("").toUpperCase();
const CORES = ["#5b4bff", "#3b82f6", "#0ea5a4", "#e0435e", "#d97706", "#8b5cf6", "#13a36e", "#ec4899"];
const corDe = (txt) => CORES[[...String(txt)].reduce((a, c) => a + c.charCodeAt(0), 0) % CORES.length];
const avatar = (nome) => `<div class="avatar" style="background:${corDe(nome)}">${esc(iniciais(nome))}</div>`;
const placa = (p, sm = false) =>
  `<div class="plate ${sm ? "sm" : ""}"><div class="plate-top"><b></b><span>BRASIL</span><b style="opacity:0"></b></div><div class="plate-num">${esc(p)}</div></div>`;
const ehMoto = (v) => v.tipo === "Moto";
const regra = (v) => (ehMoto(v) ? "Diária × dias · 10% de desconto a partir de 7 dias" : "Diária × dias + taxa fixa de R$ 40,00");
const atrasada = (l) => l.ativa && new Date(l.dataPrevistaDevolucao) < new Date();

async function api(caminho, opcoes = {}) {
  const r = await fetch("/api" + caminho, {
    headers: { "Content-Type": "application/json" },
    ...opcoes,
    body: opcoes.body ? JSON.stringify(opcoes.body) : undefined,
  });
  let dados = null;
  try { dados = await r.json(); } catch { /* corpo vazio */ }
  if (!r.ok) throw new Error((dados && dados.erro) || `Erro ${r.status}`);
  return dados;
}

/* ---------------- Dados ---------------- */
async function carregar() {
  try {
    const [resumo, veiculos, clientes, locacoes] = await Promise.all([
      api("/resumo"), api("/veiculos"), api("/clientes"), api("/locacoes"),
    ]);
    Object.assign(estado, { resumo, veiculos, clientes, locacoes, conectado: true });
  } catch (e) {
    estado.conectado = false;
    toast("Sem conexão com o servidor Java", "Verifique se o MainWeb está em execução.", "bad");
  }
  atualizarCromo();
}

function atualizarCromo() {
  const r = estado.resumo;
  $("#badge-frota").textContent = r ? r.totalVeiculos || "" : "";
  $("#badge-clientes").textContent = r ? r.clientes || "" : "";
  $("#badge-ativas").textContent = r ? r.locacoesAtivas || "" : "";
  const db = $("#db-status");
  db.className = "db-status " + (estado.conectado ? "on" : "off");
  db.querySelector("span").textContent = estado.conectado ? "Banco H2 conectado" : "Servidor offline";
}

/* ---------------- Navegação ---------------- */
function ir(view) {
  if (!VIEWS[view]) view = "painel";
  if (location.hash !== "#" + view) history.replaceState(null, "", "#" + view);
  estado.view = view;
  document.querySelectorAll("#nav button").forEach((b) => b.classList.toggle("active", b.dataset.view === view));
  render();
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function render() {
  const v = VIEWS[estado.view];
  $("#title").textContent = v.titulo;
  $("#eyebrow").textContent = v.eyebrow;
  document.title = `${v.titulo} · Locadora`;
  $("#topbar-actions").innerHTML = acoesTopo();
  const alvo = $("#view");
  alvo.innerHTML = TELAS[estado.view]();
  alvo.style.animation = "none";
  void alvo.offsetWidth;
  alvo.style.animation = "";
  depoisDeRender();
}

function acoesTopo() {
  switch (estado.view) {
    case "frota": return `<button class="btn primary" data-action="novo-veiculo">${icon("plus")}Novo veículo</button>`;
    case "clientes": return `<button class="btn primary" data-action="novo-cliente">${icon("plus")}Novo cliente</button>`;
    case "painel": return `<button class="btn" data-action="ir" data-to="devolucao">${icon("return")}Devolução</button>
                           <button class="btn primary" data-action="ir" data-to="nova">${icon("key")}Nova locação</button>`;
    case "locacoes": return `<button class="btn primary" data-action="ir" data-to="nova">${icon("plus")}Nova locação</button>`;
    default: return "";
  }
}

function vazio(ic, titulo, texto, botoes = "") {
  return `<div class="card empty"><div class="empty-icon">${icon(ic)}</div><h3>${titulo}</h3><p>${texto}</p>${botoes}</div>`;
}
const botaoExemplo = `<button class="btn primary" data-action="exemplo">${icon("sparkle")}Carregar dados de exemplo</button>`;

/* =========================================================
   TELAS
   ========================================================= */
const TELAS = {
  /* ---------------- Painel ---------------- */
  painel() {
    const r = estado.resumo;
    if (!r) return `<div class="grid kpis">${'<div class="skeleton"></div>'.repeat(4)}</div>`;
    if (r.totalVeiculos === 0 && r.clientes === 0) {
      return vazio("sparkle", "Bem-vindo à sua locadora",
        "Ainda não há veículos nem clientes no banco de dados. Cadastre pelo menu ou carregue um conjunto de exemplo para explorar o sistema.",
        `${botaoExemplo} <button class="btn" data-action="ir" data-to="frota">${icon("car")}Cadastrar veículo</button>`);
    }
    const ocup = r.totalVeiculos ? Math.round((r.locados / r.totalVeiculos) * 100) : 0;
    const recentes = [...estado.locacoes].sort((a, b) => b.id - a.id).slice(0, 6);
    const pct = (n) => (r.totalVeiculos ? (n / r.totalVeiculos) * 100 : 0);
    return `
      <div class="card hero">
        <div>
          <h2>${r.disponiveis} ${r.disponiveis === 1 ? "veículo pronto" : "veículos prontos"} para locar</h2>
          <p>${r.locacoesAtivas ? `${r.locacoesAtivas} ${r.locacoesAtivas === 1 ? "locação ativa" : "locações ativas"} no momento, somando ${brl(r.receitaEmAberto)}.` : "Nenhuma locação ativa no momento."}</p>
        </div>
        <div style="display:flex;gap:10px;flex-wrap:wrap">
          <button class="btn ghost" data-action="ir" data-to="simulador">${icon("calc")}Simular valor</button>
          <button class="btn" data-action="ir" data-to="nova">${icon("key")}Nova locação</button>
        </div>
      </div>
      <div class="grid kpis">
        <div class="card kpi"><div class="kpi-icon">${icon("car")}</div><div class="kpi-label">Frota total</div>
          <div class="kpi-value">${r.totalVeiculos}</div><div class="kpi-sub">${r.carros} carros · ${r.motos} motos</div></div>
        <div class="card kpi ok"><div class="kpi-icon">${icon("check")}</div><div class="kpi-label">Disponíveis</div>
          <div class="kpi-value">${r.disponiveis}</div><div class="kpi-sub">${100 - ocup}% da frota livre</div></div>
        <div class="card kpi warn"><div class="kpi-icon">${icon("clock")}</div><div class="kpi-label">Locações ativas</div>
          <div class="kpi-value">${r.locacoesAtivas}</div><div class="kpi-sub">${brl(r.receitaEmAberto)} em andamento</div></div>
        <div class="card kpi dark"><div class="kpi-icon">${icon("cash")}</div><div class="kpi-label">Receita registrada</div>
          <div class="kpi-value">${brl(r.receitaTotal)}</div><div class="kpi-sub">${r.locacoes} ${r.locacoes === 1 ? "locação" : "locações"} · ${r.clientes} clientes</div></div>
      </div>
      <div class="grid cols-2">
        <div class="card">
          <div class="card-head"><div><h3>Ocupação da frota</h3><p>Veículos locados agora</p></div></div>
          <div class="donut-wrap">
            <div class="donut" style="--p:${ocup}"><div><span><strong>${ocup}%</strong><small>ocupada</small></span></div></div>
            <div class="legend">
              <div><i></i>Locados<b>${r.locados}</b></div>
              <div><i class="free"></i>Disponíveis<b>${r.disponiveis}</b></div>
              <div style="flex-direction:column;align-items:stretch;gap:6px;margin-top:6px">
                <span style="display:flex;justify-content:space-between;font-size:13px"><span class="muted">Carros</span><b>${r.carros}</b></span>
                <div class="bar"><span style="width:${pct(r.carros)}%"></span></div>
                <span style="display:flex;justify-content:space-between;font-size:13px"><span class="muted">Motos</span><b>${r.motos}</b></span>
                <div class="bar"><span style="width:${pct(r.motos)}%"></span></div>
              </div>
            </div>
          </div>
        </div>
        <div class="card">
          <div class="card-head"><div><h3>Últimas locações</h3><p>Movimentação mais recente</p></div>
            <button class="btn sm ghost" data-action="ir" data-to="locacoes">Ver todas ${icon("arrow")}</button></div>
          ${recentes.length ? `<ul class="feed">${recentes.map((l) => `
            <li>${placa(l.veiculo.placa, true)}
              <div class="feed-main"><strong>${esc(l.cliente.nome)}</strong><small>${esc(l.veiculo.modelo)} · ${l.dias} ${l.dias === 1 ? "dia" : "dias"} · ${dataBR(l.dataRetirada)}</small></div>
              <div class="feed-val"><strong>${brl(l.valorTotal)}</strong>${pillSituacao(l)}</div>
            </li>`).join("")}</ul>`
            : `<div class="empty" style="padding:36px 20px"><p style="margin:0">Nenhuma locação registrada ainda.</p></div>`}
        </div>
      </div>`;
  },

  /* ---------------- Frota ---------------- */
  frota() {
    const f = estado.f.frota;
    if (!estado.veiculos.length) {
      return vazio("car", "Nenhum veículo cadastrado", "Cadastre carros e motos para começar a registrar locações.",
        `<button class="btn primary" data-action="novo-veiculo">${icon("plus")}Novo veículo</button> ${botaoExemplo}`);
    }
    const c = (fn) => estado.veiculos.filter(fn).length;
    return `
      <div class="toolbar">
        <label class="search grow">${icon("search")}<input data-input="frota.q" placeholder="Buscar por placa ou modelo…" value="${esc(f.q)}"></label>
        <div class="segmented" data-seg="frota.status">
          ${seg("todos", "Todos", f.status, estado.veiculos.length)}
          ${seg("disponiveis", "Disponíveis", f.status, c((v) => v.disponivel))}
          ${seg("locados", "Locados", f.status, c((v) => !v.disponivel))}
        </div>
        <div class="segmented" data-seg="frota.tipo">
          ${seg("todos", "Todos", f.tipo)}${seg("Carro", "Carros", f.tipo)}${seg("Moto", "Motos", f.tipo)}
        </div>
      </div>
      <div class="grid fleet" id="lista"></div>`;
  },

  /* ---------------- Clientes ---------------- */
  clientes() {
    if (!estado.clientes.length) {
      return vazio("users", "Nenhum cliente cadastrado", "Cadastre clientes com nome e CPF. O sistema impede CPF duplicado.",
        `<button class="btn primary" data-action="novo-cliente">${icon("plus")}Novo cliente</button> ${botaoExemplo}`);
    }
    return `
      <div class="toolbar">
        <label class="search grow">${icon("search")}<input data-input="clientes.q" placeholder="Buscar por nome, CPF ou ID…" value="${esc(estado.f.clientes.q)}"></label>
      </div>
      <div class="card table-wrap">
        <table>
          <thead><tr><th>Cliente</th><th>CPF</th><th class="num">Locações</th><th>Situação</th><th class="num">Total gasto</th><th></th></tr></thead>
          <tbody id="lista"></tbody>
        </table>
      </div>`;
  },

  /* ---------------- Locações ---------------- */
  locacoes() {
    const f = estado.f.locacoes;
    if (!estado.locacoes.length) {
      return vazio("list", "Nenhuma locação registrada", "As locações aparecem aqui com valor, datas e situação.",
        `<button class="btn primary" data-action="ir" data-to="nova">${icon("key")}Registrar locação</button>`);
    }
    const ativas = estado.locacoes.filter((l) => l.ativa).length;
    return `
      <div class="toolbar">
        <label class="search grow">${icon("search")}<input data-input="locacoes.q" placeholder="Buscar por cliente, placa ou modelo…" value="${esc(f.q)}"></label>
        <div class="segmented" data-seg="locacoes.situacao">
          ${seg("todas", "Todas", f.situacao, estado.locacoes.length)}
          ${seg("ativas", "Ativas", f.situacao, ativas)}
          ${seg("encerradas", "Encerradas", f.situacao, estado.locacoes.length - ativas)}
        </div>
      </div>
      <div class="card table-wrap">
        <table>
          <thead><tr><th>#</th><th>Veículo</th><th>Cliente</th><th class="num">Dias</th><th>Retirada</th><th>Devolução</th><th class="num">Valor</th><th>Situação</th><th></th></tr></thead>
          <tbody id="lista"></tbody>
        </table>
      </div>`;
  },

  /* ---------------- Nova locação ---------------- */
  nova() {
    const n = estado.nova;
    const disponiveis = estado.veiculos.filter((v) => v.disponivel);
    if (!estado.clientes.length || !disponiveis.length) {
      const falta = !estado.clientes.length ? "clientes cadastrados" : "veículos disponíveis";
      return vazio("key", `Não há ${falta}`, "Para registrar uma locação é preciso ao menos um cliente e um veículo disponível.",
        `<button class="btn primary" data-action="ir" data-to="${!estado.clientes.length ? "clientes" : "frota"}">Ir para ${!estado.clientes.length ? "Clientes" : "Frota"}</button>`);
    }
    if (n.placa && !disponiveis.some((v) => v.placa === n.placa)) n.placa = "";
    return `
      <div class="grid cols-main">
        <div class="card card-pad">
          <div class="step">
            <div class="step-n ${n.clienteId ? "done" : ""}">${n.clienteId ? icon("check") : 1}</div>
            <div class="step-body"><h3>Quem vai locar?</h3>
              <select class="input" data-nova="clienteId">
                <option value="">Selecione o cliente…</option>
                ${estado.clientes.map((c) => `<option value="${c.id}" ${String(c.id) === String(n.clienteId) ? "selected" : ""}>${esc(c.nome)} — ID ${c.id} · CPF ${cpfFmt(c.cpf)}</option>`).join("")}
              </select>
            </div>
          </div>
          <div class="step">
            <div class="step-n ${n.placa ? "done" : ""}">${n.placa ? icon("check") : 2}</div>
            <div class="step-body"><h3>Escolha um veículo disponível</h3>
              <div class="pick-list">
                ${disponiveis.map((v) => `
                  <button class="pick ${v.placa === n.placa ? "on" : ""}" data-action="nova-placa" data-placa="${esc(v.placa)}" type="button">
                    ${placa(v.placa, true)}
                    <div class="pick-info"><strong>${esc(v.modelo)}</strong><small>${v.tipo} · ${brl(v.valorDiaria)}/dia</small></div>
                  </button>`).join("")}
              </div>
            </div>
          </div>
          <div class="step" style="margin-bottom:0">
            <div class="step-n ${n.dias > 0 ? "done" : ""}">${n.dias > 0 ? icon("check") : 3}</div>
            <div class="step-body"><h3>Por quantos dias?</h3>
              ${stepperDias("nova", n.dias)}
            </div>
          </div>
        </div>
        <div id="resumo">${resumoNova()}</div>
      </div>`;
  },

  /* ---------------- Devolução ---------------- */
  devolucao() {
    const ativas = estado.locacoes.filter((l) => l.ativa);
    return `
      <div class="card card-pad" style="margin-bottom:18px">
        <form data-form="devolver-placa" class="toolbar" style="margin:0">
          <label class="search grow">${icon("search")}<input name="placa" class="upper" placeholder="Digite a placa para devolver (ex.: ABC1D23)" autocomplete="off" style="text-transform:uppercase;font-family:var(--mono);letter-spacing:.06em"></label>
          <button class="btn primary" type="submit">${icon("return")}Devolver pela placa</button>
        </form>
      </div>
      ${ativas.length ? `
        <div class="toolbar"><strong>${ativas.length} ${ativas.length === 1 ? "veículo aguardando" : "veículos aguardando"} devolução</strong></div>
        <div class="grid fleet">
          ${ativas.map((l) => `
            <div class="card vcard">
              <div class="vcard-top">${placa(l.veiculo.placa)}${atrasada(l) ? '<span class="pill bad">Atrasada</span>' : '<span class="pill warn">Em uso</span>'}</div>
              <div><h4>${esc(l.veiculo.modelo)}</h4><div class="muted" style="font-size:13px">${l.veiculo.tipo} · locação #${l.id}</div></div>
              <div class="who">${avatar(l.cliente.nome)}<div><strong>${esc(l.cliente.nome)}</strong><small>Cliente ID ${l.cliente.id}</small></div></div>
              <div>
                <div class="line"><span>Retirada</span><strong>${dataBR(l.dataRetirada)}</strong></div>
                <div class="line"><span>Previsão</span><strong>${dataBR(l.dataPrevistaDevolucao)}</strong></div>
                <div class="line"><span>${l.dias} ${l.dias === 1 ? "dia" : "dias"}</span><strong>${brl(l.valorTotal)}</strong></div>
              </div>
              <div class="vcard-actions"><button class="btn primary" data-action="devolver" data-placa="${esc(l.veiculo.placa)}">${icon("return")}Registrar devolução</button></div>
            </div>`).join("")}
        </div>`
        : vazio("check", "Nenhum veículo para devolver", "Todas as locações estão encerradas. Os veículos devolvidos voltam a ficar disponíveis automaticamente.")}`;
  },

  /* ---------------- Simulador ---------------- */
  simulador() {
    const s = estado.sim;
    if (!estado.veiculos.length) {
      return vazio("calc", "Cadastre um veículo para simular", "O simulador usa o método calcularValorLocacao de cada tipo de veículo.",
        `<button class="btn primary" data-action="ir" data-to="frota">Ir para Frota</button> ${botaoExemplo}`);
    }
    if (!s.placa || !estado.veiculos.some((v) => v.placa === s.placa)) s.placa = estado.veiculos[0].placa;
    return `
      <div class="grid cols-main">
        <div class="card card-pad">
          <div class="step"><div class="step-n">1</div><div class="step-body"><h3>Veículo</h3>
            <div class="pick-list">
              ${estado.veiculos.map((v) => `
                <button class="pick ${v.placa === s.placa ? "on" : ""}" data-action="sim-placa" data-placa="${esc(v.placa)}" type="button">
                  ${placa(v.placa, true)}
                  <div class="pick-info"><strong>${esc(v.modelo)}</strong><small>${v.tipo} · ${brl(v.valorDiaria)}/dia</small></div>
                </button>`).join("")}
            </div></div></div>
          <div class="step"><div class="step-n">2</div><div class="step-body"><h3>Dias</h3>
            ${stepperDias("sim", s.dias)}
            <input type="range" min="1" max="30" value="${Math.min(30, s.dias)}" data-range="sim" style="width:100%;margin-top:16px;accent-color:var(--accent)">
          </div></div>
          <div class="step" style="margin-bottom:0"><div class="step-n">3</div><div class="step-body"><h3>Tabela de preços deste veículo</h3>
            <div id="tabela-sim" class="card table-wrap" style="box-shadow:none"></div>
          </div></div>
        </div>
        <div id="resumo">${resumoSim()}</div>
      </div>`;
  },
};

/* ---------------- Componentes ---------------- */
function seg(valor, rotulo, atual, qtd) {
  return `<button type="button" data-val="${valor}" class="${valor === atual ? "on" : ""}">${rotulo}${qtd !== undefined ? ` <small>${qtd}</small>` : ""}</button>`;
}

function pillSituacao(l) {
  if (!l.ativa) return '<span class="pill">Encerrada</span>';
  return atrasada(l) ? '<span class="pill bad">Atrasada</span>' : '<span class="pill ok">Ativa</span>';
}

function stepperDias(alvo, dias) {
  return `
    <div class="stepper">
      <div class="stepper-box">
        <button type="button" data-action="dias-menos" data-alvo="${alvo}" aria-label="Menos um dia">${icon("minus")}</button>
        <input type="number" min="1" max="365" value="${dias}" data-dias="${alvo}" aria-label="Dias">
        <button type="button" data-action="dias-mais" data-alvo="${alvo}" aria-label="Mais um dia">${icon("plus")}</button>
      </div>
      <div class="chips">${[1, 3, 7, 15, 30].map((d) => `<button type="button" class="chip ${d === dias ? "on" : ""}" data-action="dias-set" data-alvo="${alvo}" data-d="${d}">${d} ${d === 1 ? "dia" : "dias"}</button>`).join("")}</div>
    </div>`;
}

function linhasCalculo(sim) {
  const v = sim.veiculo;
  let ajuste = "";
  if (sim.ajuste > 0) ajuste = `<div class="line plus"><span>Taxa fixa (carro)</span><strong>+ ${brl(sim.ajuste)}</strong></div>`;
  else if (sim.ajuste < 0) ajuste = `<div class="line minus"><span>Desconto de 10% (moto, 7+ dias)</span><strong>− ${brl(-sim.ajuste)}</strong></div>`;
  else if (ehMoto(v)) ajuste = `<div class="line"><span>Desconto (a partir de 7 dias)</span><strong class="muted">faltam ${7 - sim.dias} ${7 - sim.dias === 1 ? "dia" : "dias"}</strong></div>`;
  return `
    <div class="line"><span>Diária</span><strong>${brl(v.valorDiaria)}</strong></div>
    <div class="line"><span>${brl(v.valorDiaria)} × ${sim.dias} ${sim.dias === 1 ? "dia" : "dias"}</span><strong>${brl(sim.subtotal)}</strong></div>
    ${ajuste}`;
}

function caixaRegra(v, dias) {
  return `<div class="rule-box">${icon("sparkle")}<div>Valor calculado no Java por <code>${v.tipo}.calcularValorLocacao(${dias})</code> — ${regra(v)}.</div></div>`;
}

function resumoNova() {
  const n = estado.nova;
  const cliente = estado.clientes.find((c) => String(c.id) === String(n.clienteId));
  const sim = n.sim && n.sim.veiculo.placa === n.placa && n.sim.dias === n.dias ? n.sim : null;
  const pronto = cliente && n.placa && n.dias > 0 && sim;
  return `
    <div class="card summary">
      <div class="summary-hero">
        <small>Total da locação</small>
        <div class="summary-total">${sim ? brl(sim.valorTotal) : "R$ —"}</div>
        <small>${n.dias > 0 ? `${n.dias} ${n.dias === 1 ? "dia" : "dias"}` : "Informe os dias"}${sim ? ` · ${sim.veiculo.tipo.toLowerCase()}` : ""}</small>
      </div>
      <div class="summary-body">
        <div class="line"><span>Cliente</span><strong>${cliente ? esc(cliente.nome) : '<span class="muted">—</span>'}</strong></div>
        <div class="line"><span>Veículo</span><strong>${sim ? `${esc(sim.veiculo.modelo)} · ${esc(sim.veiculo.placa)}` : '<span class="muted">—</span>'}</strong></div>
        ${sim ? linhasCalculo(sim) + caixaRegra(sim.veiculo, n.dias) : '<div class="rule-box">' + icon("alert") + "<div>Escolha cliente, veículo e dias para ver o cálculo.</div></div>"}
        <button class="btn primary lg block" data-action="confirmar-locacao" ${pronto ? "" : "disabled"}>${icon("check")}Confirmar locação</button>
      </div>
    </div>`;
}

function resumoSim() {
  const s = estado.sim;
  const r = s.res && s.res.veiculo.placa === s.placa && s.res.dias === s.dias ? s.res : null;
  return `
    <div class="card summary">
      <div class="summary-hero">
        <small>Valor simulado</small>
        <div class="summary-total">${r ? brl(r.valorTotal) : "R$ —"}</div>
        <small>${s.dias} ${s.dias === 1 ? "dia" : "dias"}${r ? ` · ${esc(r.veiculo.modelo)}` : ""}</small>
      </div>
      <div class="summary-body">
        ${r ? linhasCalculo(r) + caixaRegra(r.veiculo, s.dias)
             + (r.veiculo.disponivel
               ? `<button class="btn primary lg block" data-action="locar" data-placa="${esc(r.veiculo.placa)}">${icon("key")}Locar este veículo</button>`
               : `<div class="pill warn plain" style="width:100%;justify-content:center;height:40px">Veículo locado no momento</div>`)
           : '<div class="muted">Calculando…</div>'}
      </div>
    </div>`;
}

/* ---------------- Listas filtradas ---------------- */
function renderLista() {
  const alvo = $("#lista");
  if (!alvo) return;
  if (estado.view === "frota") {
    const f = estado.f.frota;
    const q = norm(f.q);
    const lista = estado.veiculos.filter((v) =>
      (f.status === "todos" || (f.status === "disponiveis" ? v.disponivel : !v.disponivel)) &&
      (f.tipo === "todos" || v.tipo === f.tipo) &&
      (!q || norm(v.placa + " " + v.modelo).includes(q)));
    alvo.innerHTML = lista.length ? lista.map(cardVeiculo).join("")
      : `<div class="card empty" style="grid-column:1/-1"><p style="margin:0">Nenhum veículo encontrado com esses filtros.</p></div>`;
  } else if (estado.view === "clientes") {
    const q = norm(estado.f.clientes.q).replace(/[.\-]/g, "");
    const lista = estado.clientes.filter((c) => !q || norm(c.nome).includes(q) || c.cpf.includes(q) || String(c.id) === q);
    alvo.innerHTML = lista.length ? lista.map((c) => `
      <tr>
        <td><div class="who">${avatar(c.nome)}<div><strong>${esc(c.nome)}</strong><small>ID ${c.id}</small></div></div></td>
        <td class="mono">${cpfFmt(c.cpf)}</td>
        <td class="num">${c.totalLocacoes}</td>
        <td>${c.locacoesAtivas ? `<span class="pill accent">${c.locacoesAtivas} ativa${c.locacoesAtivas > 1 ? "s" : ""}</span>` : '<span class="pill">Sem locação ativa</span>'}</td>
        <td class="num strong">${brl(c.totalGasto)}</td>
        <td class="num"><button class="btn sm" data-action="locar-cliente" data-id="${c.id}">${icon("key")}Locar</button></td>
      </tr>`).join("") : `<tr><td colspan="6" class="muted" style="text-align:center;padding:30px">Nenhum cliente encontrado.</td></tr>`;
  } else if (estado.view === "locacoes") {
    const f = estado.f.locacoes;
    const q = norm(f.q);
    const lista = [...estado.locacoes].sort((a, b) => b.id - a.id).filter((l) =>
      (f.situacao === "todas" || (f.situacao === "ativas" ? l.ativa : !l.ativa)) &&
      (!q || norm(`${l.cliente.nome} ${l.veiculo.placa} ${l.veiculo.modelo}`).includes(q)));
    alvo.innerHTML = lista.length ? lista.map((l) => `
      <tr>
        <td class="muted mono">#${l.id}</td>
        <td><div class="who">${placa(l.veiculo.placa, true)}<div><strong>${esc(l.veiculo.modelo)}</strong><small>${l.veiculo.tipo}</small></div></div></td>
        <td>${esc(l.cliente.nome)}<div class="muted" style="font-size:12.5px">ID ${l.cliente.id}</div></td>
        <td class="num">${l.dias}</td>
        <td>${dataBR(l.dataRetirada)}</td>
        <td>${l.ativa ? `<span class="muted">prev. ${dataBR(l.dataPrevistaDevolucao)}</span>` : dataBR(l.dataDevolucao)}</td>
        <td class="num strong">${brl(l.valorTotal)}</td>
        <td>${pillSituacao(l)}</td>
        <td class="num">${l.ativa ? `<button class="btn sm" data-action="devolver" data-placa="${esc(l.veiculo.placa)}">${icon("return")}Devolver</button>` : ""}</td>
      </tr>`).join("") : `<tr><td colspan="9" class="muted" style="text-align:center;padding:30px">Nenhuma locação encontrada.</td></tr>`;
  }
}

function cardVeiculo(v) {
  return `
    <div class="card vcard ${v.disponivel ? "" : "off"}">
      <div class="vcard-top">
        <span class="vtype ${ehMoto(v) ? "moto" : ""}"><i>${icon(ehMoto(v) ? "moto" : "car")}</i>${v.tipo}</span>
        ${v.disponivel ? '<span class="pill ok">Disponível</span>' : '<span class="pill warn">Locado</span>'}
      </div>
      <div>${placa(v.placa)}</div>
      <div><h4>${esc(v.modelo)}</h4><div class="vcard-rule">${regra(v)}</div></div>
      <div class="vcard-price"><strong>${brl(v.valorDiaria)}</strong><span>/ dia</span></div>
      <div class="vcard-actions">
        <button class="btn sm" data-action="simular" data-placa="${esc(v.placa)}">${icon("calc")}Simular</button>
        ${v.disponivel
          ? `<button class="btn sm primary" data-action="locar" data-placa="${esc(v.placa)}">${icon("key")}Locar</button>`
          : `<button class="btn sm" data-action="devolver" data-placa="${esc(v.placa)}">${icon("return")}Devolver</button>`}
      </div>
    </div>`;
}

/* ---------------- Simulação (chama o Java) ---------------- */
let timerSim;
function agendar(fn) {
  clearTimeout(timerSim);
  timerSim = setTimeout(fn, 180);
}

async function atualizarNova() {
  const n = estado.nova;
  if (n.placa && n.dias > 0) {
    try {
      n.sim = await api(`/simulacao?placa=${encodeURIComponent(n.placa)}&dias=${n.dias}`);
    } catch (e) {
      n.sim = null;
      toast("Não foi possível calcular", e.message, "bad");
    }
  }
  const r = $("#resumo");
  if (r && estado.view === "nova") r.innerHTML = resumoNova();
}

async function atualizarSim() {
  const s = estado.sim;
  if (!s.placa || !(s.dias > 0)) return;
  try {
    s.res = await api(`/simulacao?placa=${encodeURIComponent(s.placa)}&dias=${s.dias}`);
  } catch (e) {
    toast("Não foi possível simular", e.message, "bad");
    return;
  }
  if (estado.view !== "simulador") return;
  $("#resumo").innerHTML = resumoSim();
  if (!s.tabela || s.tabela.placa !== s.placa) {
    const dias = [1, 3, 6, 7, 10, 15, 30];
    const linhas = await Promise.all(dias.map((d) => api(`/simulacao?placa=${encodeURIComponent(s.placa)}&dias=${d}`)));
    s.tabela = { placa: s.placa, linhas };
  }
  const t = $("#tabela-sim");
  if (t) {
    t.innerHTML = `<table><thead><tr><th>Dias</th><th class="num">Subtotal</th><th class="num">Ajuste</th><th class="num">Total</th></tr></thead><tbody>
      ${s.tabela.linhas.map((l) => `<tr ${l.dias === s.dias ? 'style="background:var(--accent-soft)"' : ""}>
        <td><strong>${l.dias}</strong> ${l.dias === 1 ? "dia" : "dias"}</td><td class="num">${brl(l.subtotal)}</td>
        <td class="num" style="color:${l.ajuste > 0 ? "var(--warn)" : l.ajuste < 0 ? "var(--ok)" : "var(--muted)"}">${l.ajuste ? (l.ajuste > 0 ? "+ " : "− ") + brl(Math.abs(l.ajuste)) : "—"}</td>
        <td class="num strong">${brl(l.valorTotal)}</td></tr>`).join("")}</tbody></table>`;
  }
}

function depoisDeRender() {
  renderLista();
  if (estado.view === "nova") atualizarNova();
  if (estado.view === "simulador") atualizarSim();
}

function mudarDias(alvo, valor) {
  const d = Math.max(1, Math.min(365, parseInt(valor, 10) || 1));
  const obj = alvo === "nova" ? estado.nova : estado.sim;
  obj.dias = d;
  document.querySelectorAll(`[data-dias="${alvo}"]`).forEach((i) => { if (Number(i.value) !== d) i.value = d; });
  document.querySelectorAll(`[data-action="dias-set"][data-alvo="${alvo}"]`).forEach((b) => b.classList.toggle("on", Number(b.dataset.d) === d));
  const range = $(`[data-range="${alvo}"]`);
  if (range) range.value = Math.min(30, d);
  if (alvo === "nova") {
    const n = $("#view .step:last-child .step-n");
    if (n) { n.classList.add("done"); n.innerHTML = icon("check"); }
    agendar(atualizarNova);
  } else {
    agendar(atualizarSim);
  }
}

/* =========================================================
   MODAIS
   ========================================================= */
function abrirModal(titulo, html) {
  $("#modal-title").textContent = titulo;
  $("#modal-body").innerHTML = html;
  $("#modal").hidden = false;
  setTimeout(() => { const f = $("#modal-body input:not([type=hidden]), #modal-body button.btn.primary"); if (f) f.focus(); }, 60);
}
function fecharModal() { $("#modal").hidden = true; }

function modalVeiculo() {
  abrirModal("Novo veículo", `
    <form data-form="veiculo" autocomplete="off">
      <input type="hidden" name="tipo" value="CARRO">
      <div class="type-pick">
        <button type="button" class="on" data-action="tipo" data-tipo="CARRO">${icon("car")}<strong>Carro</strong><small>Diária × dias + R$ 40,00</small></button>
        <button type="button" data-action="tipo" data-tipo="MOTO">${icon("moto")}<strong>Moto</strong><small>10% de desconto a partir de 7 dias</small></button>
      </div>
      <div class="row-2">
        <div class="field"><label for="f-placa">Placa</label><input id="f-placa" class="input upper" name="placa" maxlength="8" placeholder="ABC1D23" required></div>
        <div class="field"><label for="f-diaria">Valor da diária</label><div class="input-prefix"><span>R$</span><input id="f-diaria" class="input" name="valorDiaria" inputmode="decimal" placeholder="100,00" required></div></div>
      </div>
      <div class="field"><label for="f-modelo">Modelo</label><input id="f-modelo" class="input" name="modelo" placeholder="Ex.: Chevrolet Onix" required></div>
      <div class="field" style="margin-bottom:6px"><span class="hint">A placa precisa ser única — o sistema recusa placas repetidas (RF01).</span></div>
      <div class="modal-actions"><button type="button" class="btn ghost" data-close>Cancelar</button><button class="btn primary" type="submit">${icon("check")}Cadastrar veículo</button></div>
    </form>`);
}

function modalCliente() {
  abrirModal("Novo cliente", `
    <form data-form="cliente" autocomplete="off">
      <div class="field"><label for="f-nome">Nome completo</label><input id="f-nome" class="input" name="nome" placeholder="Ex.: Maria Silva" required></div>
      <div class="field"><label for="f-cpf">CPF</label><input id="f-cpf" class="input mono" name="cpf" data-mask="cpf" inputmode="numeric" placeholder="000.000.000-00" required>
        <span class="hint">11 dígitos. O identificador é gerado automaticamente e o CPF não pode se repetir (RF02).</span></div>
      <div class="modal-actions"><button type="button" class="btn ghost" data-close>Cancelar</button><button class="btn primary" type="submit">${icon("check")}Cadastrar cliente</button></div>
    </form>`);
}

function modalDevolucao(placaTxt) {
  const p = String(placaTxt || "").trim().toUpperCase();
  const l = estado.locacoes.find((x) => x.ativa && x.veiculo.placa === p);
  if (!l) {
    // deixa o Java responder com a mensagem de erro da regra de negócio
    devolver(p);
    return;
  }
  abrirModal("Confirmar devolução", `
    <div class="confirm-card">${placa(l.veiculo.placa)}<div><strong>${esc(l.veiculo.modelo)}</strong><div class="muted" style="font-size:13px">${esc(l.cliente.nome)} · ${l.dias} ${l.dias === 1 ? "dia" : "dias"}</div></div></div>
    <div class="line"><span>Retirada</span><strong>${dataBR(l.dataRetirada)}</strong></div>
    <div class="line"><span>Previsão de devolução</span><strong>${dataBR(l.dataPrevistaDevolucao)}</strong></div>
    <div class="line"><span>Valor da locação</span><strong>${brl(l.valorTotal)}</strong></div>
    <div class="rule-box">${icon("alert")}<div>A locação será encerrada e o veículo voltará a ficar disponível.</div></div>
    <div class="modal-actions"><button type="button" class="btn ghost" data-close>Cancelar</button>
      <button class="btn primary" data-action="confirmar-devolucao" data-placa="${esc(l.veiculo.placa)}">${icon("check")}Confirmar devolução</button></div>`);
}

/* =========================================================
   AÇÕES
   ========================================================= */
async function devolver(p) {
  try {
    const l = await api("/devolucoes", { method: "POST", body: { placa: p } });
    fecharModal();
    toast("Devolução registrada", `${l.veiculo.modelo} (${l.veiculo.placa}) está disponível novamente.`);
    await carregar();
    render();
  } catch (e) {
    toast("Não foi possível devolver", e.message, "bad");
  }
}

async function enviarFormulario(tipo, form) {
  const dados = Object.fromEntries(new FormData(form));
  const botao = form.querySelector("[type=submit]");
  if (botao) botao.disabled = true;
  try {
    if (tipo === "veiculo") {
      const v = await api("/veiculos", { method: "POST", body: dados });
      fecharModal();
      toast("Veículo cadastrado", `${v.tipo} ${v.modelo} — placa ${v.placa}.`);
    } else if (tipo === "cliente") {
      const c = await api("/clientes", { method: "POST", body: dados });
      fecharModal();
      toast("Cliente cadastrado", `${c.nome} recebeu o ID ${c.id}.`);
    } else if (tipo === "devolver-placa") {
      if (!dados.placa.trim()) throw new Error("Informe a placa do veículo.");
      if (botao) botao.disabled = false;
      modalDevolucao(dados.placa);
      return;
    }
    await carregar();
    render();
  } catch (e) {
    toast("Não foi possível concluir", e.message, "bad");
  } finally {
    if (botao) botao.disabled = false;
  }
}

async function confirmarLocacao(botao) {
  const n = estado.nova;
  botao.disabled = true;
  try {
    const l = await api("/locacoes", { method: "POST", body: { idCliente: Number(n.clienteId), placa: n.placa, dias: n.dias } });
    toast("Locação registrada!", `${l.cliente.nome} · ${l.veiculo.modelo} por ${l.dias} ${l.dias === 1 ? "dia" : "dias"} — ${brl(l.valorTotal)}.`);
    estado.nova = { clienteId: "", placa: "", dias: 3, sim: null };
    estado.f.locacoes.situacao = "todas";
    await carregar();
    ir("locacoes");
  } catch (e) {
    toast("Locação recusada", e.message, "bad");
    botao.disabled = false;
  }
}

async function carregarExemplo() {
  try {
    const r = await api("/exemplo", { method: "POST" });
    toast("Dados de exemplo", r.inseridos ? `${r.inseridos} registros gravados no banco.` : "Os dados de exemplo já estavam cadastrados.");
    await carregar();
    render();
  } catch (e) {
    toast("Erro", e.message, "bad");
  }
}

/* ---------------- Toasts ---------------- */
function toast(titulo, texto = "", tipo = "ok") {
  const el = document.createElement("div");
  el.className = "toast " + tipo;
  el.innerHTML = `${icon(tipo === "ok" ? "check" : "alert")}<div><strong>${esc(titulo)}</strong>${esc(texto)}</div>`;
  $("#toasts").appendChild(el);
  setTimeout(() => { el.classList.add("sai"); setTimeout(() => el.remove(), 300); }, tipo === "ok" ? 3500 : 5500);
}

/* =========================================================
   EVENTOS (delegação)
   ========================================================= */
document.addEventListener("click", (ev) => {
  if (ev.target.closest("[data-close]") || ev.target.id === "modal") { fecharModal(); return; }

  const nav = ev.target.closest("#nav button");
  if (nav) { ir(nav.dataset.view); return; }

  const segBtn = ev.target.closest("[data-seg] button");
  if (segBtn) {
    const [grupo, campo] = segBtn.parentElement.dataset.seg.split(".");
    estado.f[grupo][campo] = segBtn.dataset.val;
    segBtn.parentElement.querySelectorAll("button").forEach((b) => b.classList.toggle("on", b === segBtn));
    renderLista();
    return;
  }

  const a = ev.target.closest("[data-action]");
  if (!a) return;
  const d = a.dataset;
  switch (d.action) {
    case "ir": ir(d.to); break;
    case "exemplo": carregarExemplo(); break;
    case "novo-veiculo": modalVeiculo(); break;
    case "novo-cliente": modalCliente(); break;
    case "tipo":
      a.parentElement.querySelectorAll("button").forEach((b) => b.classList.toggle("on", b === a));
      a.closest("form").elements.tipo.value = d.tipo;
      break;
    case "locar": estado.nova.placa = d.placa; estado.nova.sim = null; ir("nova"); break;
    case "locar-cliente": estado.nova.clienteId = d.id; ir("nova"); break;
    case "simular": estado.sim.placa = d.placa; estado.sim.res = null; ir("simulador"); break;
    case "devolver": modalDevolucao(d.placa); break;
    case "confirmar-devolucao": a.disabled = true; devolver(d.placa); break;
    case "nova-placa":
      estado.nova.placa = d.placa;
      a.parentElement.querySelectorAll(".pick").forEach((b) => b.classList.toggle("on", b === a));
      { const n = a.closest(".step").querySelector(".step-n"); n.classList.add("done"); n.innerHTML = icon("check"); }
      atualizarNova();
      break;
    case "sim-placa":
      estado.sim.placa = d.placa;
      a.parentElement.querySelectorAll(".pick").forEach((b) => b.classList.toggle("on", b === a));
      atualizarSim();
      break;
    case "dias-menos": mudarDias(d.alvo, (d.alvo === "nova" ? estado.nova : estado.sim).dias - 1); break;
    case "dias-mais": mudarDias(d.alvo, (d.alvo === "nova" ? estado.nova : estado.sim).dias + 1); break;
    case "dias-set": mudarDias(d.alvo, d.d); break;
    case "confirmar-locacao": confirmarLocacao(a); break;
  }
});

document.addEventListener("input", (ev) => {
  const t = ev.target;
  if (t.dataset.input) {
    const [grupo, campo] = t.dataset.input.split(".");
    estado.f[grupo][campo] = t.value;
    renderLista();
  } else if (t.dataset.dias) {
    if (t.value !== "") mudarDias(t.dataset.dias, t.value);
  } else if (t.dataset.range) {
    mudarDias(t.dataset.range, t.value);
  } else if (t.dataset.mask === "cpf") {
    const n = t.value.replace(/\D/g, "").slice(0, 11);
    t.value = n.replace(/(\d{3})(\d)/, "$1.$2").replace(/(\d{3})(\d)/, "$1.$2").replace(/(\d{3})(\d{1,2})$/, "$1-$2");
  } else if (t.name === "placa") {
    t.value = t.value.toUpperCase();
  }
});

document.addEventListener("change", (ev) => {
  const t = ev.target;
  if (t.dataset.nova === "clienteId") {
    estado.nova.clienteId = t.value;
    const n = t.closest(".step").querySelector(".step-n");
    n.classList.toggle("done", !!t.value);
    n.innerHTML = t.value ? icon("check") : "1";
    atualizarNova();
  } else if (t.dataset.dias) {
    mudarDias(t.dataset.dias, t.value);
  }
});

document.addEventListener("submit", (ev) => {
  const f = ev.target.closest("[data-form]");
  if (!f) return;
  ev.preventDefault();
  enviarFormulario(f.dataset.form, f);
});

document.addEventListener("keydown", (ev) => {
  if (ev.key === "Escape" && !$("#modal").hidden) fecharModal();
});

window.addEventListener("hashchange", () => {
  const v = location.hash.slice(1);
  if (v && v !== estado.view) ir(v);
});

/* ---------------- Tema ---------------- */
function aplicarTema(tema) {
  document.documentElement.dataset.theme = tema;
  try { localStorage.setItem("locadora-tema", tema); } catch { /* armazenamento indisponível */ }
}
$("#theme-toggle").addEventListener("click", () =>
  aplicarTema(document.documentElement.dataset.theme === "dark" ? "light" : "dark"));
(() => {
  let salvo = null;
  try { salvo = localStorage.getItem("locadora-tema"); } catch { /* ignora */ }
  aplicarTema(salvo || (matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light"));
})();

/* ---------------- Início ---------------- */
(async () => {
  const inicial = location.hash.slice(1);
  estado.view = VIEWS[inicial] ? inicial : "painel";
  ir(estado.view);
  await carregar();
  render();
})();
