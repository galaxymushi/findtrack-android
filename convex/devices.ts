import { mutation, query } from "./_generated/server";
import { v } from "convex/values";

// Replaces the signed-in user's saved device list with what the phone has now.
// Called after a device is saved, renamed or removed, and on sign-in.
export const sync = mutation({
  args: {
    devices: v.array(
      v.object({
        address: v.string(),
        name: v.string(),
      })
    ),
  },
  handler: async (ctx, args) => {
    const identity = await ctx.auth.getUserIdentity();
    if (!identity) throw new Error("Not signed in");

    const rows = args.devices.slice(0, 500);
    const now = Date.now();

    const existing = await ctx.db
      .query("devices")
      .withIndex("by_token", (q) =>
        q.eq("tokenIdentifier", identity.tokenIdentifier)
      )
      .collect();

    const wanted = new Set(rows.map((row) => row.address));
    for (const row of existing) {
      if (!wanted.has(row.address)) await ctx.db.delete(row._id);
    }

    const byAddress = new Map(existing.map((row) => [row.address, row]));
    for (const row of rows) {
      const match = byAddress.get(row.address);
      if (match) {
        if (match.name !== row.name) {
          await ctx.db.patch(match._id, { name: row.name, updatedAt: now });
        }
      } else {
        await ctx.db.insert("devices", {
          tokenIdentifier: identity.tokenIdentifier,
          address: row.address,
          name: row.name,
          updatedAt: now,
        });
      }
    }

    return rows.length;
  },
});

// The signed-in user's saved devices (used by other clients later).
export const list = query({
  args: {},
  handler: async (ctx) => {
    const identity = await ctx.auth.getUserIdentity();
    if (!identity) return [];
    return await ctx.db
      .query("devices")
      .withIndex("by_token", (q) =>
        q.eq("tokenIdentifier", identity.tokenIdentifier)
      )
      .collect();
  },
});
