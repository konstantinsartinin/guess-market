import { useState } from 'react';
import {
  api,
  EventDetail,
  eventPath,
  EventSummary,
  feeLabel,
  FeeTiming,
  MarketData,
  Mechanism,
  mechanismLabel,
  money,
  num,
  OrderBook,
  same,
  SEP,
  Status,
} from './api';
import type { Act } from './App';
import { LineChart, priceSeries } from './Chart';
import { Equalizer } from './graphics';

const STATUS_PILL: Record<Status, [string, string]> = {
  DRAFT: ['', 'IDLE'],
  ACTIVE: ['active', 'ACTIVE'],
  SETTLED: ['closed', 'CLOSED'],
};

function Filter<T extends string>(props: {
  label: string;
  value: T | null;
  options: [T, string][];
  onChange: (value: T | null) => void;
}) {
  return (
    <div className="filter">
      <span>{props.label}</span>
      <button className={props.value === null ? 'toggle on' : 'toggle'} onClick={() => props.onChange(null)}>
        All
      </button>
      {props.options.map(([value, text]) => (
        <button
          key={value}
          className={props.value === value ? 'toggle on' : 'toggle'}
          onClick={() => props.onChange(value)}
        >
          {text}
        </button>
      ))}
    </div>
  );
}

export function Events(props: {
  data: MarketData;
  user: string;
  selected: EventSummary | undefined;
  onSelect: (key: string) => void;
  act: Act;
  onTrade: () => void;
  onResolve: () => void;
}) {
  const { data, selected } = props;
  const [method, setMethod] = useState<Mechanism | null>(null);
  const [status, setStatus] = useState<Status | null>(null);
  const [fee, setFee] = useState<FeeTiming | null>(null);

  const shown = data.events.filter(
    (e) =>
      (method === null || e.mechanism === method) &&
      (status === null || e.status === status) &&
      (fee === null || e.commissionTiming === fee),
  );
  const detail = selected && data.details[selected.key];

  return (
    <>
      <section className="card side events">
        <Filter
          label="Method"
          value={method}
          onChange={setMethod}
          options={[
            ['LMSR', 'LMSR'],
            ['ORDER_BOOK', 'Order Book'],
          ]}
        />
        <Filter
          label="Status"
          value={status}
          onChange={setStatus}
          options={[
            ['DRAFT', 'Not started'],
            ['ACTIVE', 'Active'],
            ['SETTLED', 'Closed'],
          ]}
        />
        <Filter
          label="Fee"
          value={fee}
          onChange={setFee}
          options={[
            ['ON_PURCHASE', 'On purchase'],
            ['ON_CLOSE', 'On close'],
          ]}
        />
        <div className="list">
          {shown.map((e) => (
            <button
              key={e.key}
              className={e.key === selected?.key ? 'listrow on' : 'listrow'}
              style={{ flexDirection: 'column', alignItems: 'stretch', gap: 6 }}
              onClick={() => props.onSelect(e.key)}
            >
              <span className="row">
                <span className="sm ink2">#{e.displayId}</span>
                <span className="bold ellipsis">{e.name}</span>
              </span>
              <span className="row sm ink2">
                <span>{mechanismLabel(e.mechanism)}</span>
                <span className={'pill ' + STATUS_PILL[e.status][0]}>{STATUS_PILL[e.status][1]}</span>
                <span>{feeLabel(e)}</span>
                <span className="grow" />
                <span>{money(e.accountBalance)}</span>
              </span>
            </button>
          ))}
        </div>
        <span className="sm ink2">
          {shown.length} of {data.events.length} events shown
        </span>
      </section>

      {detail ? (
        <EventView detail={detail} user={props.user} act={props.act} onTrade={props.onTrade} onResolve={props.onResolve} />
      ) : (
        <section className="card main" />
      )}
    </>
  );
}

function EventView(props: { detail: EventDetail; user: string; act: Act; onTrade: () => void; onResolve: () => void }) {
  const { detail, user, act } = props;
  const e = detail.summary;
  const markets = detail.state.markets;
  const isMm = same(e.marketMaker, user);
  const live = e.status === 'ACTIVE' ? 'LIVE' : e.status === 'SETTLED' ? 'ENDED' : 'IDLE';
  const yes = priceSeries(detail);

  return (
    <section className="card main">
      <div className="head" style={{ flexDirection: 'column', gap: 9 }}>
        <div className="row" style={{ alignItems: 'flex-start', gap: 14, width: '100%' }}>
          <div className="grow">
            <h2 className="xl bold">
              {e.displayId}. {e.name}
            </h2>
            <p className="base ink2 ellipsis" title={e.description}>
              {e.description}
            </p>
          </div>
          {/* Open = go trade on an active event, or the Market Maker starting their own */}
          {e.status === 'ACTIVE' && (
            <button className="btn primary" onClick={props.onTrade}>
              Trade
            </button>
          )}
          {e.status === 'DRAFT' && isMm && (
            <button
              className="btn primary"
              onClick={() => act(() => api(eventPath(e.name) + '/open', {}), `Event started`)}
            >
              Start Event
            </button>
          )}
          {e.status === 'ACTIVE' && isMm && (
            <button className="btn" onClick={props.onResolve}>
              Close &amp; Resolve…
            </button>
          )}
        </div>
        <div className="meta">
          <span className={'pill ' + STATUS_PILL[e.status][0]}>
            <Equalizer />
            {live}
          </span>
          <span>
            <span className="ink2">Method</span> <b>{mechanismLabel(e.mechanism)}</b>
          </span>
          <span>
            <span className="ink2">Status</span> <b>{e.status}</b>
          </span>
          <span>
            <span className="ink2">Market Maker</span> <b>{e.marketMaker}</b>
          </span>
          <span>
            <span className="ink2">Fee</span> <b>{feeLabel(e)}</b>
          </span>
          <span>
            <span className="ink2">Contract</span> <b>{money(e.accountBalance)}</b>
          </span>
        </div>
      </div>

      <div className="body">
        {e.status === 'SETTLED' && (
          <div className="notice">
            <span className="pill resolved">RESOLVED</span>
            <span>
              Winning option: <b>{detail.settledMarket}</b> {SEP} contract emptied to its holders
            </span>
          </div>
        )}

        {e.mechanism === 'LMSR' ? (
          <>
            <div className="pair">
              {markets.map((m, i) => (
                <div key={m.key} className={i === 0 ? 'optcard yes' : 'optcard no'}>
                  <div className="row">
                    <span className="bold grow ellipsis">
                      {i === 0 ? 'YES' : 'NO'} <span className="sm">{m.name}</span>
                    </span>
                    <span className="bold" style={{ fontSize: 22 }}>
                      {money(m.price)}
                    </span>
                  </div>
                  <div className="bar">
                    <i style={{ width: `${num(m.price) * 100}%` }} />
                  </div>
                  <span className="sm ink2">
                    {m.volume} shares {SEP} p = {num(m.price).toFixed(2)}
                  </span>
                </div>
              ))}
            </div>
            <div className="section">
              <div className="section-title">
                Share price over time <span className="grow" />
                <span className="sm ink2" style={{ fontWeight: 400 }}>
                  YES / NO {SEP} LMSR
                </span>
              </div>
              <LineChart
                range={[0, 1]}
                series={[
                  { points: yes, tone: 'yes' },
                  { points: yes.map(([t, v]) => [t, 1 - v]), tone: 'no' },
                ]}
              />
            </div>
          </>
        ) : (
          <>
            <div className="pair">
              {detail.orderBooks.map((book, i) => (
                <Book key={book.optionKey} book={book} last={markets[i]?.price} side={i === 0 ? 'YES' : 'NO'} />
              ))}
            </div>
            <div className="section">
              <div className="section-title">
                Last trade price over time <span className="grow" />
                <span className="sm ink2" style={{ fontWeight: 400 }}>
                  last trade YES
                </span>
              </div>
              <LineChart range={[0, 1]} series={[{ points: yes, tone: 'accent' }]} />
            </div>
          </>
        )}

        <div className="section">
          <div className="section-title">
            Trade history <span className="sm ink2">newest first</span>
          </div>
          <div className="table">
            <div className="thead">
              <span className="w66">#</span>
              <span className="grow">User</span>
              <span className="w150">Option</span>
              <span className="w92 num">Shares</span>
              <span className="w92 num">Paid</span>
            </div>
            {detail.history.map((t, i) => (
              <div className="trow" key={i}>
                <span className="w66 ink2 bold">#{detail.history.length - i}</span>
                <span className="grow ellipsis">{t.userName}</span>
                <span className={`w150 bold ellipsis ${t.optionName === e.optionNames[0] ? 'yes' : 'no'}`}>
                  {t.optionName}
                </span>
                <span className="w92 num">{t.quantity} shares</span>
                <span className="w92 num bold accent">{money(t.pricePaid)}</span>
              </div>
            ))}
            {detail.history.length === 0 && <div className="trow ink2">No trades yet</div>}
          </div>
        </div>

        <div className="section">
          <div className="section-title">Participants</div>
          <div className="table">
            <div className="thead">
              <span className="grow">User</span>
              <span className="w78 num">YES</span>
              <span className="w78 num">NO</span>
              <span className="w92 num">Value</span>
              <span className="w92 num">Fees paid</span>
            </div>
            {detail.participants.map((p) => (
              <div className="trow" key={p.user}>
                <span className="grow ellipsis bold">
                  {p.user}
                  {p.tag && ` (${p.tag})`}
                </span>
                <span className="w78 num">{p.yes}</span>
                <span className="w78 num">{p.no}</span>
                <span className="w92 num">{p.value}</span>
                <span className="w92 num">{p.fees}</span>
              </div>
            ))}
            {detail.participants.length === 0 && <div className="trow ink2">Nobody yet</div>}
          </div>
        </div>
      </div>
    </section>
  );
}

function Book({ book, last, side }: { book: OrderBook; last: string | undefined; side: string }) {
  const mid = book.bestBid && book.bestAsk ? money((num(book.bestBid) + num(book.bestAsk)) / 2) : '—';
  return (
    <div className="table">
      <div className="row" style={{ padding: '10px 11px 0' }}>
        <span className={side === 'YES' ? 'bold yes' : 'bold no'}>{side} Order Book</span>
        <span className="sm ink2 ellipsis grow">{book.optionName}</span>
        <span className="sm ink2">{book.orders.length} orders</span>
      </div>
      <div className="stats">
        {[
          ['Last', money(last)],
          ['Best bid', book.bestBid ?? '—'],
          ['Best ask', book.bestAsk ?? '—'],
          ['Mid', mid],
          ['Spread', book.spread ?? '—'],
        ].map(([label, value]) => (
          <span key={label}>
            <span className="xs ink2">{label}</span>
            <b>{value}</b>
          </span>
        ))}
      </div>
      <div className="thead">
        <span className="w54 num">Price</span>
        <span className="w54 num">Side</span>
        <span className="w54 num">Qty</span>
        <span className="grow">User</span>
      </div>
      {book.orders.map((o, i) => (
        <div className={o.isBid ? 'trow bid' : 'trow ask'} key={i}>
          <span className="w54 num bold">{o.price}</span>
          <span className={o.isBid ? 'w54 num yes' : 'w54 num no'}>{o.side}</span>
          <span className="w54 num">{o.quantity}</span>
          <span className="grow ellipsis">{o.user}</span>
        </div>
      ))}
      {book.orders.length === 0 && <div className="trow ink2">No resting orders</div>}
    </div>
  );
}
