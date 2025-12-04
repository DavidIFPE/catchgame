
/* app.js — Cliente WebSocket (versão reescrita) para Catch 8×8 com novo HTML */

// -----------------------------
// Estado global (encapsulado)
// -----------------------------
const Estado = {
    socket: null,
    conectado: false,
    papel: null,          // "H" ou "V"
    vezAtual: null,       // "H" ou "V"
    situacao: "WAITING",
    versao: 0
};

// -----------------------------
// Seletores de interface (IDs novos)
// -----------------------------
const $ = (sel) => document.querySelector(sel);

const UI = {
    tabuleiro: $("#game-board"),
    textoStatus: $("#status"),
    textoVez: $("#turn"),
    textoMsg: $("#message"),
    pontosH: $("#points-h"),
    pontosV: $("#points-v"),
    botaoH: $("#join-h"),
    botaoV: $("#join-v"),
    botaoReset: $("#restart")
};

// -----------------------------
// Utilidades
// -----------------------------
const parseSeguro = (raw) => {
    try { return JSON.parse(raw); } catch { return null; }
};

const gerarId = () => {
    const buf = new Uint8Array(8);
    (window.crypto || { getRandomValues: (a) => a.forEach((_, i) => (a[i] = (Math.random() * 256) | 0)) })
        .getRandomValues(buf);
    return Array.from(buf, (b) => b.toString(16).padStart(2, "0")).join("");
};

const mostrarMsg = (texto) => {
    if (UI.textoMsg) UI.textoMsg.textContent = texto;
};

const atualizarStatus = (status) => {
    const mapa = {
        WAITING: "Esperando jogadores...",
        RUNNING: "Partida em andamento",
        FINISHED: "Partida finalizada"
    };
    if (UI.textoStatus) UI.textoStatus.textContent = mapa[status] || status || "—";
};

const atualizarVez = (vez) => {
    const mapa = { H: "Jogador H", V: "Jogador V" };
    if (UI.textoVez) UI.textoVez.textContent = mapa[vez] || "—";
};

// -----------------------------
// Módulo de Rede (WebSocket)
// -----------------------------
const Rede = {
    conectar: () => {
        const esquema = location.protocol === "https:" ? "wss" : "ws";
        Estado.socket = new WebSocket(`${esquema}://${location.host}/ws`);

        Estado.socket.onopen = () => {
            Estado.conectado = true;
            mostrarMsg("Conectado. Escolha seu papel: H ou V.");
        };

        Estado.socket.onmessage = (ev) => {
            const dados = parseSeguro(ev.data);
            if (!dados) return;
            Mensagens.receber(dados);
        };

        Estado.socket.onerror = () => mostrarMsg("Erro de WebSocket.");
        Estado.socket.onclose = () => {
            Estado.conectado = false;
            mostrarMsg("Conexão encerrada.");
        };
    },

    enviar: (obj) => {
        const s = Estado.socket;
        if (s && s.readyState === WebSocket.OPEN) {
            s.send(JSON.stringify(obj));
        } else {
            mostrarMsg("Conexão não está aberta.");
        }
    }
};

// -----------------------------
// Módulo de Tabuleiro (DOM)
// -----------------------------
const Tabuleiro = {
    construir: () => {
        const el = UI.tabuleiro;
        if (!el) return;
        el.innerHTML = "";
        for (let linha = 0; linha < 8; linha++) {
            for (let col = 0; col < 8; col++) {
                const cel = document.createElement("div");
                cel.className = "cell";
                cel.setAttribute("data-r", String(linha));
                cel.setAttribute("data-c", String(col));
                el.appendChild(cel);
            }
        }
    },

    bindClicks: () => {
        const cels = UI.tabuleiro?.querySelectorAll(".cell") ?? [];
        cels.forEach((cel) => {
            cel.addEventListener("click", () => {
                const r = parseInt(cel.getAttribute("data-r"), 10);
                const c = parseInt(cel.getAttribute("data-c"), 10);
                Jogadas.tentarPosicionar(r, c);
            });
        });
    },

    renderizar: (estadoMatriz) => {
        const el = UI.tabuleiro;
        if (!el || estadoMatriz.length !== 8) return;

        const cels = el.querySelectorAll(".cell");
        cels.forEach((cel) => {
            const r = parseInt(cel.getAttribute("data-r"), 10);
            const c = parseInt(cel.getAttribute("data-c"), 10);
            const valor = estadoMatriz?.[r]?.[c];

            // Limpa marcações
            cel.classList.remove("h", "v", "xh", "xv", "is-available", "is-selected", "is-blocked");
            Array.from(cel.children).forEach((n) => n.remove());

            // Desenha conforme valor
            switch (valor) {
                case "H": {
                    cel.classList.add("h");
                    const p = document.createElement("div");
                    p.className = "piece h";
                    p.textContent = "H";
                    cel.appendChild(p);
                    break;
                }
                case "V": {
                    cel.classList.add("v");
                    const p = document.createElement("div");
                    p.className = "piece v";
                    p.textContent = "V";
                    cel.appendChild(p);
                    break;
                }
                case "HX": {
                    cel.classList.add("xh");
                    const h = document.createElement("div");
                    h.className = "hint-x h";
                    h.setAttribute("data-intensity", "2");
                    h.textContent = "X";
                    cel.appendChild(h);
                    break;
                }
                case "VX": {
                    cel.classList.add("xv");
                    const h = document.createElement("div");
                    h.className = "hint-x v";
                    h.setAttribute("data-intensity", "2");
                    h.textContent = "X";
                    cel.appendChild(h);
                    break;
                }
                default:
                    // vazio
                    break;
            }
        });
    }
};

// -----------------------------
// Módulo de Jogadas
// -----------------------------
const Jogadas = {
    tentarPosicionar: (row, col) => {
        if (!Estado.conectado) return mostrarMsg("Não conectado.");
        if (!Estado.papel) return mostrarMsg("Escolha seu papel (Entrar como H/V).");
        if (Estado.situacao !== "RUNNING") return mostrarMsg("Partida não está em andamento.");
        if (Estado.vezAtual !== Estado.papel) return mostrarMsg(`Não é sua vez. Vez de ${Estado.vezAtual}.`);

        Rede.enviar({
            type: "jogar",
            role: Estado.papel,
            jogada: { row, col }
        });
    }
};

// -----------------------------
// Tratamento de mensagens
// -----------------------------
const Mensagens = {
    receber: (msg) => {
        switch (msg.type) {
            case "STATE_UPDATE":
                EstadoAplicador.atualizarTudo(msg);
                break;
            case "EVENT":
                if (msg.message) mostrarMsg(msg.message);
                break;
            case "ERROR":
                mostrarMsg(`Erro: ${msg.message}`);
                break;
            default:
                console.warn("Tipo de mensagem não reconhecido:", msg);
        }
    }
};

const EstadoAplicador = {
    atualizarTudo: (msg) => {
        if (typeof msg.version === "number" && msg.version < Estado.versao) return;
        Estado.versao = msg.version ?? Estado.versao;

        Estado.situacao = msg.status || Estado.situacao;
        Estado.vezAtual = msg.turn || Estado.vezAtual;

        atualizarStatus(Estado.situacao);
        atualizarVez(Estado.vezAtual);

        if (msg.scores) {
            if (UI.pontosH) UI.pontosH.textContent = String(msg.scores.H ?? 0);
            if (UI.pontosV) UI.pontosV.textContent = String(msg.scores.V ?? 0);
        }

        if (Array.isArray(msg.board)) {
            Tabuleiro.renderizar(msg.board);
        }

        if (Estado.situacao === "FINISHED") {
            const placar = `(H: ${UI.pontosH?.textContent ?? 0} | V: ${UI.pontosV?.textContent ?? 0})`;
            if (msg.winner) {
                mostrarMsg(`Fim de jogo. Vencedor: ${msg.winner}. ${placar}`);
            } else {
                mostrarMsg(`Fim de jogo. Empate. ${placar}`);
            }
        }
    }
};

// -----------------------------
// Ligações de UI (botões)
// -----------------------------
const Controles = {
    ligar: () => {
        UI.botaoH?.addEventListener("click", () => {
            if (!Estado.conectado) return mostrarMsg("Não conectado. Aguarde ou recarregue.");
            Estado.papel = "H";
            Rede.enviar({ type: "entrar", desiredRole: "H" });
        });

        UI.botaoV?.addEventListener("click", () => {
            if (!Estado.conectado) return mostrarMsg("Não conectado. Aguarde ou recarregue.");
            Estado.papel = "V";
            Rede.enviar({ type: "entrar", desiredRole: "V" });
        });

        UI.botaoReset?.addEventListener("click", () => {
            if (!Estado.conectado) return mostrarMsg("Não conectado. Aguarde ou recarregue.");
            Rede.enviar({ type: "reiniciar" });
        });
    }
};

// -----------------------------
// Bootstrap
// -----------------------------
document.addEventListener("DOMContentLoaded", () => {
    Tabuleiro.construir();
    Controles.ligar();
    Tabuleiro.bindClicks();
    Rede.conectar();
});
