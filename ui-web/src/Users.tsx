import { useState } from 'react';
import { api, EventSummary, feeLabel, MarketData, mechanismLabel, money, num, same, SEP } from './api';
import type { Act } from './App';
import { balanceSeries, LineChart } from './Chart';
import { Sparkline } from './graphics';

export function Users(props: {
  data: MarketData;
  user: string;
  selected: EventSummary | undefined;
  onSelect: (key: string) => void;
  act: Act;
  onDeposit: () => void;
}) {
  const { data, user, selected } = props;
  const account = data.account;
  const balance = num(account.balance);

  const myEvents = data.events.flatMap((e) => {
    const me = data.details[e.key]?.participants.find((p) => same(p.user, user));
    const owner = same(e.marketMaker, user);
    return owner || (me && (me.yes > 0 || me.no > 0)) ? [{ e, me, owner }] : [];
  });
  const isMm = myEvents.some((row) => row.owner);

  return (
    <>
      <section className="card side users">
        <div className="row xs bold ink2">
          <span className="grow">User</span>
          <span>Balance</span>
        </div>
        {/* A directory of everyone on the server; you can only ever act as yourself */}
        <div className="list">
          {data.users.map((u) => {
            const me = same(u.username, user);
            return (
              <div key={u.username} className={me ? 'listrow plain on' : 'listrow plain'}>
                <span className="grow">
                  <span className="bold ellipsis" style={{ display: 'block' }}>
                    {u.username}
                  </span>
                  <span className="xs ink2">
                    {u.marketMaker ? 'Market Maker' : 'Trader'}
                    {me ? ' (you)' : u.online ? '' : ' · offline'}
                  </span>
                </span>
                <span className={num(u.balance) < 0 ? 'balcell neg' : 'balcell'}>{money(u.balance)}</span>
              </div>
            );
          })}
        </div>
        <button className="btn primary" onClick={props.onDeposit}>
          Deposit Funds
        </button>
      </section>

      <section className="card main">
        <div className="head" style={{ alignItems: 'center' }}>
          <div className="grow">
            <div className="row" style={{ gap: 9 }}>
              <h2 className="xl bold">{user}</h2>
              <span className={account.blocked ? 'pill blocked' : isMm ? 'pill mm' : 'pill'}>
                {account.blocked ? 'BLOCKED' : isMm ? 'MARKET MAKER' : 'TRADER'}
              </span>
            </div>
            <p className="base ink2">Active in {myEvents.length} events</p>
          </div>
          <Sparkline negative={balance < 0} />
          <div style={{ textAlign: 'right' }}>
            <div className="base ink2">Balance</div>
            <div className={balance < 0 ? 'balance neg' : 'balance'}>{money(account.balance)}</div>
          </div>
        </div>

        <div className="body">
          {account.blocked && (
            <div className="notice blocked">
              <span className="pill blocked">BLOCKED</span>
              <span>
                This account reached a negative balance. All trading actions are disabled until you deposit enough
                funds to bring it back above zero.
              </span>
            </div>
          )}

          <div className="section">
            <div className="section-title">
              Account balance over time <span className="grow" />
              <span className="sm ink2" style={{ fontWeight: 400 }}>
                every trade, fee and payout
              </span>
            </div>
            <LineChart series={[{ points: balanceSeries(account), tone: balance < 0 ? 'no' : 'accent' }]} />
          </div>

          <div className="section">
            <div className="section-title">Events participation / owner</div>
            <div className="table">
              <div className="thead">
                <span className="grow">Event</span>
                <span className="w92">Role</span>
                <span className="w78">Type</span>
                <span className="w78 num">YES</span>
                <span className="w78 num">NO</span>
                <span className="w92 num">P/L</span>
              </div>
              {myEvents.map(({ e, me, owner }) => {
                const pnl = e.status === 'SETTLED' ? (me?.pnl ?? '$0.00') : '—';
                return (
                  <div
                    key={e.key}
                    className={e.key === selected?.key ? 'trow click on' : 'trow click'}
                    onClick={() => props.onSelect(e.key)}
                  >
                    <span className="grow ellipsis">{e.name}</span>
                    <span className="w92 ink2">{owner ? 'Market Maker' : 'Trader'}</span>
                    <span className="w78 ink2">{mechanismLabel(e.mechanism)}</span>
                    <span className="w78 num">{me?.yes ?? 0}</span>
                    <span className="w78 num">{me?.no ?? 0}</span>
                    <span className={num(pnl) < 0 ? 'w92 num pnl neg' : 'w92 num pnl'}>{pnl}</span>
                  </div>
                );
              })}
              {myEvents.length === 0 && <div className="trow ink2">You are not part of any event yet</div>}
            </div>
          </div>

          {/* key: a different event starts with a fresh form */}
          {selected ? (
            <TradePanel key={selected.key} {...props} event={selected} />
          ) : (
            <div className="card2 base ink2" style={{ padding: '13px 14px' }}>
              Select an event to trade.
            </div>
          )}

          <div className="section">
            <div className="section-title">
              Account activity <span className="grow" />
              <span className="sm ink2" style={{ fontWeight: 400 }}>
                newest first
              </span>
            </div>
            <div className="table">
              <div className="thead">
                <span className="w150">Time</span>
                <span className="w92">Type</span>
                <span className="grow">Details</span>
                <span className="w92 num">Amount</span>
                <span className="w92 num">Balance</span>
              </div>
              {/* seq is not unique across entries, so the position is the key */}
              {[...account.entries].reverse().map((row, i) => (
                <div className="trow" key={account.entries.length - i}>
                  <span className="w150 ink2">{row.at}</span>
                  <span className="w92 ink2">{row.type}</span>
                  <span className="grow ellipsis">{row.note}</span>
                  <span className="w92 num">{row.amount}</span>
                  <span className="w92 num">{row.balanceAfter}</span>
                </div>
              ))}
              {account.entries.length === 0 && (
                <div className="trow ink2">Nothing yet. Deposit funds to start trading.</div>
              )}
            </div>
          </div>
        </div>
      </section>
    </>
  );
}

function TradePanel(props: { data: MarketData; user: string; act: Act; event: EventSummary }) {
  const { data, user, event: e } = props;
  const detail = data.details[e.key];
  const markets = detail?.state.markets ?? [];
  const me = detail?.participants.find((p) => same(p.user, user));
  const held = [me?.yes ?? 0, me?.no ?? 0];
  const isBook = e.mechanism === 'ORDER_BOOK';

  const [option, setOption] = useState(0);
  const [side, setSide] = useState<'BUY' | 'SELL'>('BUY');
  const [quantity, setQuantity] = useState('50');
  const [price, setPrice] = useState('0.62');

  const qty = Number(quantity);
  const qtyOk = Number.isInteger(qty) && qty > 0;
  const unit = isBook ? Number(price) : num(markets[option]?.price);
  const priceOk = unit > 0;
  const cost = qty * unit;

  let hint: string;
  let allowed = false;
  if (!qtyOk) hint = 'Shares must be a positive whole number.';
  else if (!priceOk) hint = 'Price per share must be positive.';
  else if (data.account.blocked) hint = 'Trading is disabled because this account is blocked.';
  else if (e.status !== 'ACTIVE') hint = 'Trading is only available for ACTIVE events.';
  else if (side === 'SELL' && !same(e.marketMaker, user) && qty > held[option])
    hint = `Cannot sell ${qty} shares; you only hold ${held[option]}.`;
  else if (side === 'BUY' && num(data.account.balance) < cost)
    hint = `Insufficient balance. Required: ${money(cost)}, available: ${money(data.account.balance)}`;
  else {
    allowed = true;
    hint =
      side === 'SELL'
        ? 'Sell order will match existing bids or rest as an ask.'
        : isBook
          ? 'Buy order will match existing asks or rest as a bid.'
          : 'Orders execute immediately against the market maker.';
  }

  const submit = () =>
    props.act(
      () =>
        api('/orders', {
          event: e.name,
          option: markets[option].key,
          side,
          price: isBook ? price.trim() : markets[option].price,
          quantity: String(qty),
        }),
      `Order placed ${SEP} ${side === 'BUY' ? 'Bought' : 'Sold'} ${qty} ${e.optionNames[option]}`,
    );

  return (
    <div className="card2 section" style={{ padding: '13px 14px', gap: 9 }}>
      <div className="row" style={{ alignItems: 'baseline' }}>
        <span className="lg bold grow ellipsis">
          {e.displayId}. {e.name}
        </span>
        <span className="sm ink2">
          {mechanismLabel(e.mechanism)} {SEP} Status: {e.status} {SEP} Fee: {feeLabel(e)}
        </span>
      </div>
      <div className="pair">
        {markets.map((m, i) => (
          <button
            key={m.key}
            className={`optcard pick ${i === 0 ? 'yes' : 'no'}${option === i ? ' on' : ''}`}
            onClick={() => setOption(i)}
          >
            <span className="row">
              <span className={i === 0 ? 'bold yes grow ellipsis' : 'bold no grow ellipsis'}>
                {i === 0 ? 'YES' : 'NO'} <span className="sm">{m.name}</span>
              </span>
              <span className={i === 0 ? 'xl bold yes' : 'xl bold no'}>{money(m.price)}</span>
            </span>
            <span className="sm ink2">You hold {held[i]} shares</span>
          </button>
        ))}
      </div>
      <div className="tradeform">
        <label>
          Action
          <span>
            <button className={side === 'BUY' ? 'seg on' : 'seg'} onClick={() => setSide('BUY')}>
              Buy
            </button>
            <button className={side === 'SELL' ? 'seg on' : 'seg'} onClick={() => setSide('SELL')}>
              Sell
            </button>
          </span>
        </label>
        <label>
          Shares
          <input
            className={qtyOk ? 'field' : 'field bad'}
            inputMode="numeric"
            value={quantity}
            onChange={(ev) => setQuantity(ev.target.value)}
          />
        </label>
        {isBook && (
          <label>
            Price / share
            <input
              className={priceOk ? 'field' : 'field bad'}
              inputMode="decimal"
              value={price}
              onChange={(ev) => setPrice(ev.target.value)}
            />
          </label>
        )}
        <label>
          Estimated cost
          <span className="lg bold" style={{ color: 'var(--ink)', padding: '7px 0' }}>
            {qtyOk && priceOk ? money(cost) : '—'}
          </span>
        </label>
        <button className="btn primary" disabled={!allowed} onClick={submit}>
          Place {side === 'BUY' ? 'Buy' : 'Sell'} Order
        </button>
      </div>
      <span className="sm ink2">{hint}</span>
    </div>
  );
}
