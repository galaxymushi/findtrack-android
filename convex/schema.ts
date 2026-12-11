import { defineSchema, defineTable } from "convex/server";
import { v } from "convex/values";

// FindTrack cloud data. One row per Clerk user, plus that user's saved devices.
export default defineSchema({
  users: defineTable({
    tokenIdentifier: v.string(),
    email: v.optional(v.string()),
    name: v.optional(v.string()),
    createdAt: v.number(),
    updatedAt: v.number(),
  }).index("by_token", ["tokenIdentifier"]),

  devices: defineTable({
    tokenIdentifier: v.string(),
    address: v.string(),
    name: v.string(),
    updatedAt: v.number(),
  })
    .index("by_token", ["tokenIdentifier"])
    .index("by_token_address", ["tokenIdentifier", "address"]),
});
