import {
  App,
  applyDocumentTheme,
  applyHostStyleVariables,
} from '@modelcontextprotocol/ext-apps';

interface RollPayload {
  roll?: number;
  sides?: number;
  critical?: 'success' | 'fail' | 'none';
}

const dieStage = document.getElementById('die-stage') as HTMLDivElement;
const dieNumber = document.getElementById('die-number') as HTMLSpanElement;
const badge = document.getElementById('badge') as HTMLSpanElement;
const statusEl = document.getElementById('status') as HTMLDivElement;
const rollBtn = document.getElementById('roll-btn') as HTMLButtonElement;
const historyEl = document.getElementById('history') as HTMLDivElement;

const recentRolls: number[] = [];
const MAX_HISTORY = 8;

const app = new App({ name: 'D20 Dice Roller', version: '1.0.0' }, {});

function applyTheme(ctx: ReturnType<App['getHostContext']>) {
  if (!ctx) return;
  if (ctx.theme) applyDocumentTheme(ctx.theme);
  if (ctx.styles?.variables) applyHostStyleVariables(ctx.styles.variables);
}

function setRolling(rolling: boolean) {
  rollBtn.disabled = rolling;
  rollBtn.textContent = rolling ? 'Rolling…' : 'Roll d20';
  dieStage.classList.toggle('rolling', rolling);
  if (rolling) {
    dieStage.classList.remove('pop', 'crit-success', 'crit-fail');
    badge.className = 'badge';
    badge.textContent = 'Rolling';
    statusEl.className = 'status';
    statusEl.textContent = 'Rolling a 20-sided die…';
  }
}

function extractRoll(result: {
  structuredContent?: Record<string, unknown>;
  content?: Array<{ type: string; text?: string }>;
}): number | null {
  const sc = result.structuredContent as RollPayload | undefined;
  if (typeof sc?.roll === 'number' && Number.isFinite(sc.roll)) {
    return sc.roll;
  }
  const textBlock = result.content?.find((c) => c.type === 'text' && typeof c.text === 'string');
  if (textBlock?.text) {
    const match = textBlock.text.match(/\b(20|1\d|[1-9])\b/);
    if (match) return Number(match[1]);
  }
  return null;
}

function renderHistory() {
  if (recentRolls.length === 0) {
    historyEl.hidden = true;
    return;
  }
  historyEl.hidden = false;
  historyEl.replaceChildren();
  const label = document.createElement('span');
  label.className = 'history-label';
  label.textContent = 'Recent:';
  historyEl.appendChild(label);

  for (const val of recentRolls) {
    const chip = document.createElement('span');
    chip.className = 'history-chip';
    if (val === 20) chip.classList.add('crit-success');
    else if (val === 1) chip.classList.add('crit-fail');
    chip.textContent = String(val);
    historyEl.appendChild(chip);
  }
}

function showRoll(roll: number) {
  setRolling(false);
  dieNumber.textContent = String(roll);

  // Retrigger pop animation
  dieStage.classList.remove('pop', 'crit-success', 'crit-fail');
  void dieStage.offsetWidth;
  dieStage.classList.add('pop');

  badge.className = 'badge';
  statusEl.className = 'status';

  if (roll === 20) {
    dieStage.classList.add('crit-success');
    badge.classList.add('crit-success');
    badge.textContent = 'Natural 20!';
    statusEl.textContent = 'Critical success!';
  } else if (roll === 1) {
    dieStage.classList.add('crit-fail');
    badge.classList.add('crit-fail');
    badge.textContent = 'Natural 1';
    statusEl.textContent = 'Critical fail!';
  } else {
    badge.textContent = 'd20';
    statusEl.textContent = `You rolled a ${roll}`;
  }

  recentRolls.unshift(roll);
  if (recentRolls.length > MAX_HISTORY) {
    recentRolls.length = MAX_HISTORY;
  }
  renderHistory();
}

function rollLocally(): number {
  const buf = new Uint32Array(1);
  crypto.getRandomValues(buf);
  return (buf[0] % 20) + 1;
}

// Register handlers BEFORE connect() so no host notification is missed.
app.ontoolinput = () => {
  setRolling(true);
};

app.ontoolresult = (result) => {
  const roll = extractRoll(result);
  if (roll !== null) {
    showRoll(roll);
  } else {
    setRolling(false);
    statusEl.className = 'status error';
    statusEl.textContent = 'Could not read roll result.';
  }
};

app.ontoolcancelled = () => {
  setRolling(false);
  badge.textContent = 'Cancelled';
  statusEl.textContent = 'Roll was cancelled.';
};

app.onhostcontextchanged = (ctx) => {
  applyTheme(ctx);
};

rollBtn.addEventListener('click', async () => {
  setRolling(true);
  try {
    const caps = app.getHostCapabilities();
    if (caps?.serverTools) {
      const result = await app.callServerTool({ name: 'roll_d20', arguments: {} });
      const roll = extractRoll(result);
      if (roll !== null) {
        showRoll(roll);
        return;
      }
    }
    showRoll(rollLocally());
  } catch (err) {
    setRolling(false);
    statusEl.className = 'status error';
    statusEl.textContent = err instanceof Error ? err.message : 'Failed to roll d20';
  }
});

async function init() {
  try {
    await app.connect();
    applyTheme(app.getHostContext());
  } catch (err) {
    statusEl.className = 'status error';
    statusEl.textContent = err instanceof Error ? err.message : 'Failed to connect to host';
  }
}

void init();
