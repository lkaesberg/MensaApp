// deno test supabase/functions/_shared/caller_test.ts
import { assertEquals } from 'https://deno.land/std@0.224.0/assert/mod.ts';
import { callerRole, serviceOnly } from './caller.ts';

const b64url = (s: string) => btoa(s).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
const token = (payload: unknown) => `${b64url('{"alg":"HS256"}')}.${b64url(JSON.stringify(payload))}.signature`;
const call = (authorization?: string, extra: Record<string, string> = {}) =>
  new Request('https://x.test/functions/v1/mensa-menu-sync', {
    method: 'POST',
    headers: { ...(authorization === undefined ? {} : { Authorization: authorization }), ...extra },
  });

Deno.test('only the service role key starts the function', async () => {
  let runs = 0;
  const handler = serviceOnly(() => {
    runs++;
    return new Response('ran');
  });
  const ok = await handler(call(`Bearer ${token({ role: 'service_role', ref: 'abc' })}`));
  assertEquals([ok.status, await ok.text(), runs], [200, 'ran', 1]);

  for (
    const authorization of [
      undefined,
      '',
      'Bearer',
      'Bearer not-a-token',
      'Bearer a.b.c',
      'Bearer sb_publishable_abc',
      `Bearer ${token({ role: 'anon' })}`,
      `Bearer ${token({ role: 'authenticated', app_metadata: { role: 'service_role' } })}`,
      `Bearer ${token({ role: ['service_role'] })}`,
      `Bearer ${token(null)}`,
      `Basic ${token({ role: 'service_role' })}`,
    ]
  ) {
    const res = await handler(call(authorization));
    assertEquals([authorization, res.status, runs], [authorization, 403, 1]);
    await res.body?.cancel();
  }
});

Deno.test('the key counts in the Authorization header only, the one the gateway checks', () => {
  assertEquals(callerRole(call(undefined, { apikey: token({ role: 'service_role' }) })), null);
});

Deno.test('payloads of any length and with url-safe characters are read', () => {
  for (let i = 0; i < 6; i++) {
    assertEquals(callerRole(call(`Bearer ${token({ pad: '?>~'.repeat(i) + 'x'.repeat(i), role: 'service_role' })}`)), 'service_role');
  }
});
