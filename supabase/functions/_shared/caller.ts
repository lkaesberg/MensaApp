// Who may start a function: serviceOnly() lets in our own cron jobs, which send
// the service role key, and answers everyone else with a 403.
//
// The gateway has checked the token's signature before the function runs, so
// reading its role is enough. That holds only while verify_jwt is on: it is
// pinned in supabase/config.toml for every function that uses this.

/** The role in the request's bearer token, or null when there is no readable token. */
export function callerRole(req: Request): string | null {
  const token = req.headers.get('Authorization')?.match(/^Bearer\s+(\S+)$/i)?.[1];
  const parts = token?.split('.');
  if (parts?.length !== 3) return null;
  try {
    const role = JSON.parse(atob(parts[1].replace(/-/g, '+').replace(/_/g, '/')))?.role;
    return typeof role === 'string' ? role : null;
  } catch {
    return null;
  }
}

/** Wraps a handler so that only calls with the service role key reach it; all others get a 403. */
export function serviceOnly(
  handler: (req: Request) => Response | Promise<Response>,
): (req: Request) => Response | Promise<Response> {
  return (req) => {
    if (callerRole(req) === 'service_role') return handler(req);
    return new Response(JSON.stringify({ error: 'service role only' }), {
      status: 403,
      headers: { 'Content-Type': 'application/json' },
    });
  };
}
