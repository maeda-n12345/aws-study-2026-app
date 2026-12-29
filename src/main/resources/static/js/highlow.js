(() => {
  "use strict";

  const form = document.getElementById("highlow-form");
  const options = document.getElementById("highlow-options");
  const playScreen = document.getElementById("highlow-play");
  const resultScreen = document.getElementById("highlow-result");
  const recoverButton = document.getElementById("highlow-recover");
  const parentCard = document.getElementById("highlow-parent-card");
  const status = document.getElementById("highlow-status");
  const outcome = document.getElementById("highlow-outcome");
  const suits = {
    HEART: { name: "ハート", mark: "♥", color: "#a32f40" },
    SPADE: { name: "スペード", mark: "♠", color: "#1b2e30" },
    CLUB: { name: "クラブ", mark: "♣", color: "#1b2e30" },
    DIAMOND: { name: "ダイヤ", mark: "♦", color: "#a32f40" }
  };

  // 数字とスートを使ってカードの画像を描画する。
  function drawCard(canvas, card) {
    const suit = suits[card.suit];
    canvas.setAttribute("aria-label", suit.name + "の" + card.label);

    const context = canvas.getContext("2d");
    const { width, height } = canvas;
    context.fillStyle = "#fff";
    context.fillRect(0, 0, width, height);

    context.strokeStyle = "#c8d7d3";
    context.lineWidth = 2;
    context.strokeRect(9, 9, width - 18, height - 18);

    context.fillStyle = suit.color;
    context.textAlign = "center";
    context.textBaseline = "middle";
    context.font = "bold 37px Georgia, serif";
    context.fillText(card.label, 40, 40);
    context.fillText(suit.mark, 40, 76);
    context.fillText(card.label, width - 40, height - 40);
    context.fillText(suit.mark, width - 40, height - 76);
    context.font = "134px Georgia, serif";
    context.fillText(suit.mark, width / 2, height / 2);
  }

  async function post(url, body) {
    const headers = { Accept: "application/json" };
    const token = document.querySelector('meta[name="_csrf"]')?.content;
    const headerName = document.querySelector('meta[name="_csrf_header"]')?.content;
    if (token && headerName) {
      headers[headerName] = token;
    }

    const response = await fetch(url, { method: "POST", headers, body });
    if (!response.redirected && response.status === 409) {
      return null;
    }
    if (response.redirected || !response.ok) {
      throw new Error("対戦結果の取得に失敗しました。");
    }
    return response.json();
  }

  function showResult(result) {
    const won = result.gameResult === "WIN";
    const playerCard = result.playerCard;

    drawCard(document.getElementById("highlow-result-parent"), result.dealerCard);
    drawCard(document.getElementById("highlow-result-player"), playerCard);
    document.getElementById("highlow-drawn").textContent =
      "あなたは" + suits[playerCard.suit].name + "の" + playerCard.label + "を引きました。";
    document.getElementById("highlow-verdict").textContent =
      won ? "予想はアタリ！" : "予想はハズレ！";
    outcome.textContent = won ? "WIN" : "LOSE";
    outcome.classList.toggle("highlow-win", won);
    document.getElementById("highlow-continue").textContent =
      won ? "継続しますか？" : "もう一度やりますか？";

    playScreen.hidden = true;
    resultScreen.hidden = false;
    outcome.focus();
  }

  function showRecovery(message) {
    status.textContent = message;
    recoverButton.hidden = false;
    recoverButton.focus();
  }

  form.addEventListener("submit", async (event) => {
    event.preventDefault();
    if (options.disabled) {
      return;
    }

    const body = new URLSearchParams({
      prediction: form.elements.prediction.value
    });
    options.disabled = true;
    status.textContent = "対戦結果を取得しています…";

    try {
      const result = await post(form.action, body);
      if (!result) {
        showRecovery("この対戦の受付は終了しました。親カードを取得し直してください。");
        return;
      }

      status.textContent = "";
      showResult(result);
    } catch {
      // サーバーで対戦が確定した可能性があるため、予想の再送信は受け付けない。
      showRecovery("対戦結果を確認できませんでした。親カードを取得し直してください。");
    }
  });

  // 親カードの数字とスートは、Thymeleafが画面に埋め込む。
  drawCard(parentCard, parentCard.dataset);
  options.disabled = false;
})();
