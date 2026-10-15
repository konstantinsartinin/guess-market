import { FormEvent, ReactNode, useCallback, useEffect, useRef, useState } from 'react';
import {
  api,
  ApiError,
  ChatMessage,
  CHEVRON,
  EventDetail,
  eventPath,
  GLYPH,
  Ledger,
  MarketData,
  money,
  num,
  optionTitle,
  same,
  Sync,
} from './api';
import { Events } from './Events';
import { MarketChart, Pinwheel } from './graphics';
import { Users } from './Users';

export type Act = (work: () => Promise<unknown>, done: string) => Promise<void>;

const SKINS = [
  ['rose-pine-dawn', 'Rosé Pine Dawn'],
  ['catppuccin', 'Catppuccin'],
  ['gruvbox', 'Gruvbox'],
];

function useSetting(key: string, initial: string): [string, (value: string) => void] {
  const [value, setValue] = useState(() => {
    try {
      return localStorage.getItem(key) ?? initial;
    } catch {
      return initial;
    }
  });
  const set = (next: string) => {
    setValue(next);
    try {
      localStorage.setItem(key, next);
    } catch {
    }
  };
  return [value, set];
}

export function App() {
  const [user, setUser] = useState<string | null | undefined>(undefined);
  const [notice, setNotice] = useState<string | null>(null);
  const [skin, setSkin] = useSetting('gm-skin', SKINS[0][0]);
  const [animations, setAnimations] = useSetting('gm-animations', 'on');

  useEffect(() => {
    document.documentElement.dataset.skin = skin;
    document.documentElement.classList.toggle('anim', animations === 'on');
  }, [skin, animations]);

  useEffect(() => {
    api<Ledger>('/user/account')
      .then((account) => setUser(account.owner))
      .catch(() => setUser(null));
  }, []);

  const leave = useCallback((why?: string) => {
    setNotice(why ?? null);
    setUser(null);
  }, []);

  const controls = (
    <>
      <button
        className={animations === 'on' ? 'btn icon on' : 'btn icon'}
        title="Toggle animations"
        aria-label="Toggle animations"
        aria-pressed={animations === 'on'}
        onClick={() => setAnimations(animations === 'on' ? 'off' : 'on')}
      >
        <Pinwheel />
      </button>
      <select className="select" aria-label="Skin" value={skin} onChange={(e) => setSkin(e.target.value)}>
        {SKINS.map(([id, name]) => (
          <option key={id} value={id}>
            {name}
          </option>
        ))}
      </select>
    </>
  );

  if (user === undefined) return null;
  if (user === null) return <Login notice={notice} onLoggedIn={setUser} />;
  return <Market user={user} onLoggedOut={leave} controls={controls} />;
}

function Login({ notice, onLoggedIn }: { notice: string | null; onLoggedIn: (user: string) => void }) {
  const [name, setName] = useState('');
  const [error, setError] = useState(notice);
  const [busy, setBusy] = useState(false);

  async function submit(e: FormEvent) {
    e.preventDefault();
    setBusy(true);
    setError(null);
    try {
      const res = await api<{ username: string }>('/login', { username: name });
      onLoggedIn(res.username);
    } catch (err) {
      setError((err as Error).message);
      setBusy(false);
    }
  }

  return (
    <main className="login">
      <form className="card" onSubmit={submit}>
        <h1 className="xl bold">Guess Market</h1>
        <p className="base ink2">Sign in to a market server</p>
        <label className="base ink2" htmlFor="username" style={{ marginTop: 8 }}>
          User name
        </label>
        <input id="username" className="field" autoFocus value={name} onChange={(e) => setName(e.target.value)} />
        {error && <p className="base bold no">{error}</p>}
        <button className="btn primary" style={{ marginTop: 8 }} disabled={busy || name.trim() === ''}>
          Log in
        </button>
      </form>
    </main>
  );
}

function Market(props: { user: string; onLoggedOut: (why?: string) => void; controls: ReactNode }) {
  const { user, onLoggedOut } = props;
  const [data, setData] = useState<MarketData | null>(null);
  const [tab, setTab] = useState<'events' | 'users'>('events');
  const [selectedKey, setSelectedKey] = useState<string | null>(null);
  const [dialog, setDialog] = useState<'deposit' | 'resolve' | null>(null);
  const [offline, setOffline] = useState(false);
  const [toast, setToast] = useState<string | null>(null);
  const refresh = useRef<() => Promise<void>>(async () => {});

  useEffect(() => {
    let stopped = false;
    let version = -1;
    let timer: number | undefined;

    async function pull() {
      const sync = await api<Sync>(`/sync?since=${version}`);
      if (!sync.changed) return;
      const details = await Promise.all(sync.events.map((e) => api<EventDetail>(eventPath(e.name))));
      if (stopped || sync.version < version) return;
      version = sync.version;
      setData({
        events: sync.events,
        details: Object.fromEntries(details.map((d) => [d.summary.key, d])),
        users: sync.users,
        account: sync.account,
      });
    }

    async function tick() {
      try {
        await pull();
        setOffline(false);
      } catch (err) {
        if (err instanceof ApiError && err.status === 401) {
          stopped = true;
          onLoggedOut('Your session ended. Please log in again.');
        } else {
          setOffline(true);
        }
      }
    }

    async function loop() {
      await tick();
      if (!stopped) timer = window.setTimeout(loop, 1000);
    }

    refresh.current = tick;
    loop();
    return () => {
      stopped = true;
      window.clearTimeout(timer);
    };
  }, [onLoggedOut]);

  useEffect(() => {
    if (!toast) return;
    const timer = window.setTimeout(() => setToast(null), 2500);
    return () => window.clearTimeout(timer);
  }, [toast]);

  const act: Act = useCallback(async (work, done) => {
    try {
      await work();
      setToast(done);
    } catch (err) {
      setToast((err as Error).message);
    }
    await refresh.current();
  }, []);

  async function logout() {
    try {
      await api('/logout', {});
    } catch {
    }
    onLoggedOut();
  }

  const selected = data?.events.find((e) => e.key === selectedKey) ?? data?.events[0];
  const detail = selected && data?.details[selected.key];

  return (
    <div className="app">
      <div className="windowbar">Guess Market</div>

      <div className="toolbar">
        <button className="btn primary" onClick={logout}>
          Log out
        </button>
        <div className="path card2 grow">
          <span className="ink2">{CHEVRON}</span>
          <span className="ellipsis">{window.location.host}/guess-market</span>
        </div>
        {props.controls}
      </div>

      {offline && <div className="banner">Cannot reach the server. Retrying every second…</div>}

      {data === null || data.events.length === 0 ? (
        <div className="empty">
          <MarketChart />
          <p className="xl bold">{data === null ? 'Loading the market…' : 'No events yet'}</p>
          {data !== null && (
            <p className="ink2" style={{ maxWidth: 420 }}>
              Events are uploaded from the desktop client. They appear here by themselves.
            </p>
          )}
        </div>
      ) : (
        <>
          <div className="tabs">
            <button className={tab === 'events' ? 'tab on' : 'tab'} onClick={() => setTab('events')}>
              Events
            </button>
            <button className={tab === 'users' ? 'tab on' : 'tab'} onClick={() => setTab('users')}>
              Users
            </button>
            <span className="grow" />
            <span className="tabinfo">
              <span style={{ paddingRight: 12 }}>acting as {user}</span>
              ACCOUNT BALANCE
              <span className={num(data.account.balance) < 0 ? 'lg bold no' : 'lg bold accent'}>
                {money(data.account.balance)}
              </span>
            </span>
          </div>

          {/* key: a new element per tab, so the fade-in runs on every switch */}
          <div className="content fade" key={tab}>
            {tab === 'events' ? (
              <Events
                data={data}
                user={user}
                selected={selected}
                onSelect={setSelectedKey}
                act={act}
                onTrade={() => setTab('users')}
                onResolve={() => setDialog('resolve')}
              />
            ) : (
              <Users
                data={data}
                user={user}
                selected={selected}
                onSelect={setSelectedKey}
                act={act}
                onDeposit={() => setDialog('deposit')}
              />
            )}
          </div>
        </>
      )}

      <div className="statusbar">
        <span className="grow">
          {data === null
            ? ` IDLE ${CHEVRON}`
            : `  ${GLYPH.file} ${user} ${CHEVRON}  ${GLYPH.bolt} ${data.events.length} events ${CHEVRON}  ${GLYPH.users}  ${data.users.length} users`}
        </span>
        <Chat user={user} onError={setToast} />
      </div>

      {dialog === 'deposit' && (
        <DepositDialog
          onCancel={() => setDialog(null)}
          onConfirm={(amount) => {
            setDialog(null);
            act(() => api('/user/deposit', { amount }), `Deposited ${money(amount)}`);
          }}
        />
      )}
      {dialog === 'resolve' && detail && (
        <ResolveDialog
          detail={detail}
          onCancel={() => setDialog(null)}
          onConfirm={(i) => {
            setDialog(null);
            act(
              () => api(eventPath(detail.summary.name) + '/resolve', { option: detail.state.markets[i].key }),
              `Event resolved as ${detail.summary.optionNames[i]}`,
            );
          }}
        />
      )}

      {toast && (
        <div className="toast" role="status">
          {toast}
        </div>
      )}
    </div>
  );
}

function Chat({ user, onError }: { user: string; onError: (message: string) => void }) {
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [open, setOpen] = useState(false);
  const [unread, setUnread] = useState(0);
  const [text, setText] = useState('');
  const openRef = useRef(open);
  openRef.current = open;
  const list = useRef<HTMLDivElement>(null);

  useEffect(() => {
    let stopped = false;
    let last = 0;
    let timer: number | undefined;
    async function loop() {
      try {
        const said = await api<ChatMessage[]>(`/chat?since=${last}`);
        if (!stopped && said.length > 0) {
          last = said[said.length - 1].id;
          setMessages((m) => [...m, ...said]);
          if (!openRef.current) setUnread((n) => n + said.length);
        }
      } catch {
      }
      if (!stopped) timer = window.setTimeout(loop, 1000);
    }
    loop();
    return () => {
      stopped = true;
      window.clearTimeout(timer);
    };
  }, []);

  useEffect(() => {
    if (list.current) list.current.scrollTop = list.current.scrollHeight;
  }, [messages, open]);

  async function send(e: FormEvent) {
    e.preventDefault();
    const line = text.trim();
    if (line === '') return;
    setText('');
    try {
      await api('/chat', { text: line.slice(0, 500) });
    } catch (err) {
      onError((err as Error).message);
    }
  }

  return (
    <>
      <button
        className={open ? 'chatbtn on' : 'chatbtn'}
        title="Chat"
        aria-label="Chat"
        aria-expanded={open}
        onClick={() => {
          setOpen(!open);
          setUnread(0);
        }}
      >
        {GLYPH.chat}
        {unread > 0 && ` ${unread}`}
      </button>
      {open && (
        <div className="card chat">
          <p className="base bold">Chat</p>
          <div className="chatlist" ref={list}>
            {messages.map((m) => (
              <div key={m.id}>
                <div className={same(m.sender, user) ? 'xs bold accent' : 'xs bold ink2'}>
                  {m.sender}  {m.at}
                </div>
                <div className="base">{m.text}</div>
              </div>
            ))}
          </div>
          <form className="row" onSubmit={send}>
            <input
              className="field grow"
              placeholder="Message everyone"
              autoFocus
              value={text}
              onChange={(e) => setText(e.target.value)}
            />
            <button className="btn primary" disabled={text.trim() === ''}>
              Send
            </button>
          </form>
        </div>
      )}
    </>
  );
}

function DepositDialog(props: { onCancel: () => void; onConfirm: (amount: string) => void }) {
  const [amount, setAmount] = useState('');
  const valid = num(amount) > 0;
  return (
    <div className="scrim">
      <form
        className="card dialog"
        onSubmit={(e) => {
          e.preventDefault();
          if (valid) props.onConfirm(amount.trim());
        }}
      >
        <header>Deposit funds</header>
        <div>
          <label className="base ink2" htmlFor="amount">
            Amount to add to your account
          </label>
          <input
            id="amount"
            className={amount !== '' && !valid ? 'field bad' : 'field'}
            style={{ width: '100%' }}
            autoFocus
            placeholder="100.00"
            inputMode="decimal"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
          />
        </div>
        <footer>
          <button type="button" className="btn" onClick={props.onCancel}>
            Cancel
          </button>
          <button className="btn primary" disabled={!valid}>
            Deposit
          </button>
        </footer>
      </form>
    </div>
  );
}

function ResolveDialog(props: { detail: EventDetail; onCancel: () => void; onConfirm: (option: number) => void }) {
  const [option, setOption] = useState<number | null>(null);
  const e = props.detail.summary;
  return (
    <div className="scrim">
      <div className="card dialog" style={{ width: 470 }}>
        <header>Close &amp; resolve event</header>
        <div>
          <p className="base ink2">
            Pick the option the event ended with. The contract account is emptied to holders of the winning option; a
            close-time fee is moved to the market maker. This cannot be undone.
          </p>
          <div className="row">
            {[0, 1].map((i) => (
              <button
                key={i}
                className={`resolveopt ${i === 0 ? 'yes' : 'no'}${option === i ? ' on' : ''}`}
                onClick={() => setOption(i)}
              >
                {optionTitle(e, i)}
              </button>
            ))}
          </div>
        </div>
        <footer>
          <button className="btn" onClick={props.onCancel}>
            Cancel
          </button>
          <button
            className="btn destructive"
            disabled={option === null}
            onClick={() => option !== null && props.onConfirm(option)}
          >
            Resolve as {option === null ? '…' : option === 0 ? 'YES' : 'NO'}
          </button>
        </footer>
      </div>
    </div>
  );
}
