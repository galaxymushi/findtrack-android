import { mutation, query } from "./_generated/server";
import { v } from "convex/values";

// Creates the signed-in user's row on first sync, then keeps it current.
export const upsert = mutation({
  args: {
    email: v.union(v.string(), v.null()),
    name: v.union(v.string(), v.null()),
  },
  handler: async (ctx, args) => {
    const identity = await ctx.auth.getUserIdentity();
    if (!identity) throw new Error("Not signed in");

    const email = args.email ?? identity.email ?? undefined;
    const name =
      args.name ?? (email ? email.split("@")[0] : undefined);
    const now = Date.now();

    const existing = await ctx.db
      .query("users")
      .withIndex("by_token", (q) =>
        q.eq("tokenIdentifier", identity.tokenIdentifier)
      )
      .unique();

    if (existing) {
      await ctx.db.patch(existing._id, { email, name, updatedAt: now });
      return existing._id;
    }

    return await ctx.db.insert("users", {
      tokenIdentifier: identity.tokenIdentifier,
      email,
      name,
      createdAt: now,
      updatedAt: now,
    });
  },
});

// The signed-in user's profile, for account screens.
export const me = query({
  args: {},
  handler: async (ctx) => {
    const identity = await ctx.auth.getUserIdentity();
    if (!identity) return null;
    return await ctx.db
      .query("users")
      .withIndex("by_token", (q) =>
        q.eq("tokenIdentifier", identity.tokenIdentifier)
      )
      .unique();
  },
});
