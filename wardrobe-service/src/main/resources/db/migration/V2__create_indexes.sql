-- Additional performance indexes for Wardrobe Manager
-- These indexes optimize common query patterns

-- Users table indexes (additional)
CREATE INDEX IF NOT EXISTS idx_users_created_at ON users(created_at DESC);

-- Wardrobe items advanced indexes
CREATE INDEX IF NOT EXISTS idx_wardrobe_items_brand ON wardrobe_items(brand) WHERE brand IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_wardrobe_items_color ON wardrobe_items(color) WHERE color IS NOT NULL;

-- Composite indexes for complex queries
CREATE INDEX IF NOT EXISTS idx_wardrobe_items_filter ON wardrobe_items(owner_id, type, season, created_at DESC);

-- Outfits advanced indexes
CREATE INDEX IF NOT EXISTS idx_outfits_user_created ON outfits(user_id, created_at DESC);

-- Outfit items advanced indexes
CREATE INDEX IF NOT EXISTS idx_outfit_items_outfit_role ON outfit_items(outfit_id, role);

-- Full-text search indexes (for future search functionality)
-- CREATE INDEX IF NOT EXISTS idx_wardrobe_items_fulltext ON wardrobe_items
-- USING gin (to_tsvector('english', COALESCE(brand, '') || ' ' || COALESCE(color, '') || ' ' || type));

-- Partial indexes for active data
CREATE INDEX IF NOT EXISTS idx_users_active ON users(id, email, name) WHERE id > 0;
CREATE INDEX IF NOT EXISTS idx_wardrobe_items_active ON wardrobe_items(id, owner_id, type) WHERE id > 0;
CREATE INDEX IF NOT EXISTS idx_outfits_active ON outfits(id, user_id, title) WHERE id > 0;
