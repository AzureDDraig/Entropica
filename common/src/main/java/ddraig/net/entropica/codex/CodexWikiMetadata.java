package ddraig.net.entropica.codex;

import ddraig.net.entropica.codex.CodexCategoryRegistry.CodexNode;
import ddraig.net.entropica.data.CelestialJournalData;
import ddraig.net.entropica.data.CodexPlayerData;
import ddraig.net.entropica.event.CodexCraftingLockHandler;
import ddraig.net.entropica.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Organizes all Entropic Codex nodes and the 13 Scholar's Journal Lore volumes
 * into sub-folders, concentric progression ring constellations (Option 5),
 * Mob Bestiary discovery states, and cross-category wiki links.
 */
public final class CodexWikiMetadata {

    public static final String CAT_GETTING_STARTED = "GETTING STARTED";
    public static final String CAT_MATERIALS = "MATERIALS";
    public static final String CAT_MATERIA = "MATERIA";
    public static final String CAT_MACHINERY = "MACHINERY";
    public static final String CAT_MULTIBLOCKS = "MULTIBLOCKS";
    public static final String CAT_ENVIRONMENT = "ENVIRONMENT & NATURE";
    public static final String CAT_MAGIC = "MAGIC";
    public static final String CAT_LORE = "LORE";

    public static final List<String> RING_CATEGORIES = List.of(
            CAT_MATERIALS,
            CAT_MATERIA,
            CAT_MACHINERY,
            CAT_MULTIBLOCKS,
            CAT_ENVIRONMENT,
            CAT_MAGIC
    );

    public static final List<String> ALL_WIKI_CATEGORIES = List.of(
            CAT_GETTING_STARTED,
            CAT_MATERIALS,
            CAT_MATERIA,
            CAT_MACHINERY,
            CAT_MULTIBLOCKS,
            CAT_ENVIRONMENT,
            CAT_MAGIC,
            CAT_LORE
    );

    public enum StarState {
        SHINING,
        PARTIAL,
        DIM,
        MYSTERY
    }

    public record WikiArticle(
            String id,
            String title,
            String category,
            String subFolder,
            String summary,
            String content,
            @Nullable String prerequisiteId,
            ItemStack icon,
            boolean isParentHub,
            boolean isLoreEntry,
            int loreVolume,
            int loreEntryIndex,
            int branchColor,
            List<String> mobEntityIds,
            @Nullable CodexNode backingNode
    ) {
        public boolean isMobBestiaryEntry() {
            return !mobEntityIds.isEmpty();
        }
    }

    public record StarPlacement(
            WikiArticle article,
            int ringIndex,      // 0 = Center, 1 = Inner, 2 = Middle, 3 = Outer
            float normX,        // -1.0 .. +1.0 relative to chart ellipse radius
            float normY,        // -1.0 .. +1.0 relative to chart ellipse radius
            @Nullable String connectToId
    ) {
    }

    public record ConstellationChartPage(
            int pageIndex,
            int totalPages,
            List<StarPlacement> stars
    ) {
    }

    public record ConstellationSubGroup(
            String id,
            String tabTitle,
            int accentColor,
            List<ConstellationChartPage> pages
    ) {
    }

    private static Map<String, WikiArticle> ARTICLES_BY_ID = null;
    private static List<WikiArticle> ALL_ARTICLES = null;

    private CodexWikiMetadata() {
    }

    public static synchronized void ensureInitialized() {
        if (ARTICLES_BY_ID != null) {
            return;
        }
        initializeFromNodes(CodexCategoryRegistry.ALL_NODES);
    }

    public static synchronized void initializeFromNodes(List<CodexNode> sourceNodes) {
        Map<String, WikiArticle> map = new LinkedHashMap<>();
        List<WikiArticle> list = new ArrayList<>();

        // 1. Wrap all standard CodexCategoryRegistry nodes
        for (CodexNode node : sourceNodes) {
            String subFolder = classifySubFolder(node);
            int branchCol = resolveBranchColor(node.category, subFolder, node.id);
            List<String> mobIds = resolveMobEntityIds(node);

            WikiArticle article = new WikiArticle(
                    node.id,
                    node.title,
                    node.category,
                    subFolder,
                    node.summary,
                    node.content,
                    node.prerequisiteId,
                    node.icon == null ? new ItemStack(Items.BOOK) : node.icon,
                    node.isParentHub,
                    false,
                    0,
                    -1,
                    branchCol,
                    mobIds,
                    node
            );
            map.put(article.id(), article);
            list.add(article);
        }

        // 2. Build Lore chapter entries from all 13 Scholar's Journals (Volumes I - XIII)
        for (int volNum = 1; volNum <= CelestialJournalData.TOTAL_VOLUMES; volNum++) {
            CelestialJournalData.JournalVolume vol = CelestialJournalData.getVolume(volNum);
            String folderName = "Vol. " + vol.roman() + " — " + vol.shortTitle();
            ItemStack journalIcon = getJournalVolumeIcon(volNum);
            int accent = 0xFF000000 | (vol.guiAccentColor() & 0x00FFFFFF);

            List<CelestialJournalData.JournalEntry> entries = vol.entries();
            for (int idx = 0; idx < entries.size(); idx++) {
                CelestialJournalData.JournalEntry entry = entries.get(idx);
                String id = CodexPlayerData.toLoreNodeId(volNum, idx);
                String prevId = (idx == 0) ? null : CodexPlayerData.toLoreNodeId(volNum, idx - 1);

                String snippet = extractLoreSummary(vol, entry);
                String plainSearchBody = flattenLoreText(entry);

                WikiArticle loreArticle = new WikiArticle(
                        id,
                        entry.title(),
                        CAT_LORE,
                        folderName,
                        snippet,
                        plainSearchBody,
                        prevId,
                        journalIcon,
                        idx == 0,
                        true,
                        volNum,
                        idx,
                        accent,
                        List.of(),
                        null
                );
                map.put(id, loreArticle);
                list.add(loreArticle);
            }
        }

        ARTICLES_BY_ID = Collections.unmodifiableMap(map);
        ALL_ARTICLES = Collections.unmodifiableList(list);
    }

    public static List<WikiArticle> getAllArticles() {
        ensureInitialized();
        return ALL_ARTICLES;
    }

    @Nullable
    public static WikiArticle getArticleIfInitialized(String id) {
        if (id == null || ARTICLES_BY_ID == null) return null;
        return ARTICLES_BY_ID.get(id);
    }

    @Nullable
    public static WikiArticle getArticle(String id) {
        if (id == null) return null;
        ensureInitialized();
        return ARTICLES_BY_ID.get(id);
    }

    public static List<WikiArticle> getArticlesForCategory(String category) {
        ensureInitialized();
        List<WikiArticle> out = new ArrayList<>();
        for (WikiArticle a : ALL_ARTICLES) {
            if (a.category().equals(category)) {
                out.add(a);
            }
        }
        return out;
    }

    public static Map<String, List<WikiArticle>> getSubFolderTree(String category) {
        ensureInitialized();
        Map<String, List<WikiArticle>> grouped = new LinkedHashMap<>();
        for (WikiArticle a : ALL_ARTICLES) {
            if (a.category().equals(category)) {
                grouped.computeIfAbsent(a.subFolder(), k -> new ArrayList<>()).add(a);
            }
        }
        return grouped;
    }

    public static int getTotalLoreEntryCount() {
        int total = 0;
        for (int v = 1; v <= CelestialJournalData.TOTAL_VOLUMES; v++) {
            total += CelestialJournalData.getVolume(v).entries().size();
        }
        return total;
    }

    public static StarState getStarState(WikiArticle article, CodexPlayerData data) {
        if (article == null) return StarState.DIM;

        // 1. Lore Journal Entries: Entry-by-entry archival!
        if (article.isLoreEntry()) {
            return data.isLoreEntryArchived(article.loreVolume(), article.loreEntryIndex())
                    ? StarState.SHINING
                    : StarState.MYSTERY;
        }

        // 2. Mob Bestiary Entries: Unseen -> MYSTERY, Spotted -> PARTIAL, Defeated/Tamed -> SHINING
        if (article.isMobBestiaryEntry()) {
            boolean anyFull = false;
            boolean anyObs = false;
            for (String mobId : article.mobEntityIds()) {
                if (data.isMobFullyUnlocked(mobId)) {
                    anyFull = true;
                    break;
                }
                if (data.isMobObserved(mobId)) {
                    anyObs = true;
                }
            }
            if (anyFull) return StarState.SHINING;
            if (anyObs) return StarState.PARTIAL;
            return StarState.MYSTERY;
        }

        // 3. Standard Guide Entries: Open Wiki + Shining Trail!
        if (article.isParentHub() || data.isStarShining(article.id())) {
            return StarState.SHINING;
        }
        return StarState.DIM;
    }

    public static boolean canReadArticle(WikiArticle article, CodexPlayerData data) {
        if (article == null) return false;
        StarState state = getStarState(article, data);
        return state != StarState.MYSTERY;
    }

    public static String getDisplayTitle(WikiArticle article, CodexPlayerData data) {
        if (article == null) return "";
        if (getStarState(article, data) == StarState.MYSTERY) {
            return "???";
        }
        return article.title();
    }

    public static int countShiningStars(String category, CodexPlayerData data) {
        int lit = 0;
        for (WikiArticle a : getArticlesForCategory(category)) {
            if (getStarState(a, data) == StarState.SHINING) {
                lit++;
            }
        }
        return lit;
    }

    public static int getCategoryColor(String category) {
        return switch (category) {
            case CAT_GETTING_STARTED -> 0xFF22E55E;
            case CAT_MATERIALS -> 0xFFFFA500;
            case CAT_MATERIA -> 0xFF00E5FF;
            case CAT_MACHINERY -> 0xFFFF4444;
            case CAT_MULTIBLOCKS -> 0xFFFFD700;
            case CAT_ENVIRONMENT -> 0xFF38F25B;
            case CAT_MAGIC -> 0xFFC04CFD;
            case CAT_LORE -> 0xFFF59E0B;
            default -> 0xFF00D9FF;
        };
    }

    public static String getCategoryHubId(String category) {
        return switch (category) {
            case CAT_GETTING_STARTED -> "hub_getting_started";
            case CAT_MATERIALS -> "hub_materials";
            case CAT_MATERIA -> "hub_materia";
            case CAT_MACHINERY -> "hub_machinery";
            case CAT_MULTIBLOCKS -> "hub_multiblocks";
            case CAT_ENVIRONMENT -> "hub_environment";
            case CAT_MAGIC -> "hub_magic";
            case CAT_LORE -> "lore_vol1_0";
            default -> "hub_getting_started";
        };
    }

    public static String getCategoryShortDescription(String category) {
        return switch (category) {
            case CAT_GETTING_STARTED -> "Technomantic Primer, Arkanist Monocle, and foundational Crucible extraction.";
            case CAT_MATERIALS -> "Elemental ores, budding crystal geodes, indigenous hides, amber, and tinted glass.";
            case CAT_MATERIA -> "Essence Tiers T1–T6, pneumatic pipes, pressure valves, and fluid routing.";
            case CAT_MACHINERY -> "Eidolic Lathes, Crucibles, Gravitational Anchors, and Graviton Bouncepads.";
            case CAT_MULTIBLOCKS -> "Runic Scribing Engine, Modular Astral Altars, and Fission Reactors.";
            case CAT_ENVIRONMENT -> "20+ elemental biomes, botanical flora, and the living Mob Bestiary.";
            case CAT_MAGIC -> "Magic Circles, Chalk Circuits, 6-ring Spellcrafting, Forcefields, and Astral Optics.";
            case CAT_LORE -> "The 13 Scholar's Journals of Mount Aetheria — archived chapter-by-chapter as you read.";
            default -> "Entropic Codex knowledge chapter.";
        };
    }

    public static ItemStack getJournalVolumeIcon(int volumeNumber) {
        try {
            Item item = switch (volumeNumber) {
                case 1 -> ModItems.CELESTIAL_JOURNAL_VOL1.get();
                case 2 -> ModItems.CELESTIAL_JOURNAL_VOL2.get();
                case 3 -> ModItems.CELESTIAL_JOURNAL_VOL3.get();
                case 4 -> ModItems.CELESTIAL_JOURNAL_VOL4.get();
                case 5 -> ModItems.CELESTIAL_JOURNAL_VOL5.get();
                case 6 -> ModItems.CELESTIAL_JOURNAL_VOL6.get();
                case 7 -> ModItems.CELESTIAL_JOURNAL_VOL7.get();
                case 8 -> ModItems.CELESTIAL_JOURNAL_VOL8.get();
                case 9 -> ModItems.CELESTIAL_JOURNAL_VOL9.get();
                case 10 -> ModItems.CELESTIAL_JOURNAL_VOL10.get();
                case 11 -> ModItems.CELESTIAL_JOURNAL_VOL11.get();
                case 12 -> ModItems.CELESTIAL_JOURNAL_VOL12.get();
                default -> ModItems.CELESTIAL_JOURNAL_VOL13.get();
            };
            return new ItemStack(item);
        } catch (Throwable ignored) {
            return new ItemStack(Items.WRITTEN_BOOK);
        }
    }

    // =========================================================================
    // OPTION 5: PLANAR CONCENTRIC PROGRESSION RING CONSTELLATION BUILDER
    // (Mathematically guaranteed zero crossing paths & zero star overlaps)
    // =========================================================================

    private static final int MAX_OUTER_STARS_PER_PAGE = 12;

    public static List<ConstellationSubGroup> buildConstellationGroups(String category) {
        ensureInitialized();
        List<ConstellationSubGroup> groups = new ArrayList<>();

        if (CAT_LORE.equals(category)) {
            for (int v = 1; v <= CelestialJournalData.TOTAL_VOLUMES; v++) {
                CelestialJournalData.JournalVolume vol = CelestialJournalData.getVolume(v);
                List<WikiArticle> volArticles = new ArrayList<>();
                for (WikiArticle a : getArticlesForCategory(CAT_LORE)) {
                    if (a.loreVolume() == v) volArticles.add(a);
                }
                if (!volArticles.isEmpty()) {
                    int accent = 0xFF000000 | (vol.guiAccentColor() & 0x00FFFFFF);
                    WikiArticle centerAnchor = volArticles.get(0);
                    List<WikiArticle> rest = volArticles.subList(1, volArticles.size());
                    groups.add(new ConstellationSubGroup(
                            "lore_vol_" + v,
                            "Vol. " + vol.roman(),
                            accent,
                            paginateLoreIntoSpiralRings(centerAnchor, rest)
                    ));
                }
            }
            return groups;
        }

        List<WikiArticle> catArticles = getArticlesForCategory(category);
        if (catArticles.isEmpty()) return groups;

        // Compact chapters fit cleanly into one planar concentric constellation!
        if (catArticles.size() <= MAX_OUTER_STARS_PER_PAGE + 1) {
            WikiArticle hub = findCenterAnchor(catArticles, getCategoryHubId(category));
            List<WikiArticle> children = new ArrayList<>();
            for (WikiArticle a : catArticles) {
                if (!a.id().equals(hub.id())) children.add(a);
            }
            groups.add(new ConstellationSubGroup(
                    "all",
                    "✦ Constellation",
                    getCategoryColor(category),
                    paginateTreeIntoPlanarRings(hub, children)
            ));
            return groups;
        }

        // Large chapters (Environment & Nature, Magic) split cleanly by Sub-Folder tabs!
        Map<String, List<WikiArticle>> byFolder = getSubFolderTree(category);
        for (Map.Entry<String, List<WikiArticle>> entry : byFolder.entrySet()) {
            String folder = entry.getKey();
            List<WikiArticle> items = entry.getValue();
            if (items.isEmpty()) continue;

            WikiArticle anchor = items.get(0);
            for (WikiArticle candidate : items) {
                if (candidate.isParentHub()
                        || "env_biomes".equals(candidate.id())
                        || "env_flora".equals(candidate.id())
                        || "env_fauna".equals(candidate.id())
                        || "magic_spellcrafting".equals(candidate.id())
                        || "magic_astral".equals(candidate.id())) {
                    anchor = candidate;
                    break;
                }
            }

            List<WikiArticle> rest = new ArrayList<>();
            for (WikiArticle a : items) {
                if (!a.id().equals(anchor.id())) {
                    rest.add(a);
                }
            }

            int accent = anchor.branchColor();
            groups.add(new ConstellationSubGroup(
                    folder.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_"),
                    folder,
                    accent,
                    paginateTreeIntoPlanarRings(anchor, rest)
            ));
        }

        return groups;
    }

    private static WikiArticle findCenterAnchor(List<WikiArticle> list, String preferredId) {
        for (WikiArticle a : list) {
            if (a.id().equals(preferredId) || a.isParentHub()) return a;
        }
        return list.get(0);
    }

    /**
     * Lays out Scholar's Journal chapters along a monotonic outward constellation spiral
     * (< 300 degrees total sweep per page) so sequential chapter lines never cross or overlap.
     */
    private static List<ConstellationChartPage> paginateLoreIntoSpiralRings(
            WikiArticle centerAnchor,
            List<WikiArticle> chapters
    ) {
        List<ConstellationChartPage> pages = new ArrayList<>();
        if (chapters.isEmpty()) {
            pages.add(new ConstellationChartPage(0, 1, List.of(new StarPlacement(centerAnchor, 0, 0f, 0f, null))));
            return pages;
        }

        int totalPages = (int) Math.ceil((double) chapters.size() / MAX_OUTER_STARS_PER_PAGE);
        for (int p = 0; p < totalPages; p++) {
            int from = p * MAX_OUTER_STARS_PER_PAGE;
            int to = Math.min(chapters.size(), from + MAX_OUTER_STARS_PER_PAGE);
            List<WikiArticle> slice = chapters.subList(from, to);

            List<StarPlacement> placements = new ArrayList<>(slice.size() + 1);
            placements.add(new StarPlacement(centerAnchor, 0, 0f, 0f, null));

            double startAngle = -Math.PI * 0.62;
            double totalSweep = Math.min(Math.PI * 1.58, slice.size() * 0.42); // Strictly < 285 deg (no wrap-around!)
            int count = slice.size();

            for (int i = 0; i < count; i++) {
                WikiArticle ch = slice.get(i);
                float t = (count == 1) ? 0.5f : ((float) i / (count - 1));
                float r = 0.34f + 0.60f * t;
                int ringIdx = (r < 0.50f) ? 1 : ((r < 0.78f) ? 2 : 3);
                double angle = startAngle + totalSweep * t;

                float nx = (float) (Math.cos(angle) * r);
                float ny = (float) (Math.sin(angle) * r);
                String connectTo = (i == 0) ? centerAnchor.id() : slice.get(i - 1).id();
                placements.add(new StarPlacement(ch, ringIdx, nx, ny, connectTo));
            }

            pages.add(new ConstellationChartPage(p, totalPages, Collections.unmodifiableList(placements)));
        }
        return pages;
    }

    /**
     * Groups chapter nodes into subtree-preserving pages and lays each page out using
     * Planar Radial Sector Tree Drawing (strictly monotonic radii + narrow convex sub-wedges),
     * guaranteeing 0 crossing constellation paths and 0 star overlaps.
     */
    private static List<ConstellationChartPage> paginateTreeIntoPlanarRings(
            WikiArticle centerAnchor,
            List<WikiArticle> allNodes
    ) {
        List<ConstellationChartPage> pages = new ArrayList<>();
        if (allNodes.isEmpty()) {
            pages.add(new ConstellationChartPage(0, 1, List.of(new StarPlacement(centerAnchor, 0, 0f, 0f, null))));
            return pages;
        }

        Set<String> allIds = new LinkedHashSet<>();
        allIds.add(centerAnchor.id());
        Map<String, WikiArticle> byId = new LinkedHashMap<>();
        byId.put(centerAnchor.id(), centerAnchor);
        for (WikiArticle a : allNodes) {
            allIds.add(a.id());
            byId.put(a.id(), a);
        }

        // Build full adjacency list rooted at centerAnchor
        Map<String, List<WikiArticle>> fullChildren = new LinkedHashMap<>();
        for (WikiArticle a : allNodes) {
            String pId = resolveVisibleParentInSlice(a, centerAnchor.id(), allIds);
            fullChildren.computeIfAbsent(pId, k -> new ArrayList<>()).add(a);
        }

        // Partition top-level branches into pages of <= MAX_OUTER_STARS_PER_PAGE while keeping subtrees together
        List<List<WikiArticle>> pageSlices = new ArrayList<>();
        List<WikiArticle> currentSlice = new ArrayList<>();

        List<WikiArticle> topBranches = fullChildren.getOrDefault(centerAnchor.id(), List.of());
        for (WikiArticle top : topBranches) {
            List<WikiArticle> subtree = new ArrayList<>();
            collectSubtreeDfs(top, fullChildren, subtree);

            if (subtree.size() > MAX_OUTER_STARS_PER_PAGE) {
                if (!currentSlice.isEmpty()) {
                    pageSlices.add(currentSlice);
                    currentSlice = new ArrayList<>();
                }
                for (int i = 0; i < subtree.size(); i += MAX_OUTER_STARS_PER_PAGE) {
                    pageSlices.add(new ArrayList<>(subtree.subList(i, Math.min(subtree.size(), i + MAX_OUTER_STARS_PER_PAGE))));
                }
            } else {
                if (!currentSlice.isEmpty() && currentSlice.size() + subtree.size() > MAX_OUTER_STARS_PER_PAGE) {
                    pageSlices.add(currentSlice);
                    currentSlice = new ArrayList<>();
                }
                currentSlice.addAll(subtree);
            }
        }
        if (!currentSlice.isEmpty()) {
            pageSlices.add(currentSlice);
        }
        if (pageSlices.isEmpty()) {
            pageSlices.add(new ArrayList<>(allNodes.subList(0, Math.min(allNodes.size(), MAX_OUTER_STARS_PER_PAGE))));
        }

        int totalPages = pageSlices.size();
        for (int p = 0; p < totalPages; p++) {
            List<WikiArticle> slice = pageSlices.get(p);
            List<StarPlacement> placements = buildPlanarPagePlacements(centerAnchor, slice);
            pages.add(new ConstellationChartPage(p, totalPages, Collections.unmodifiableList(placements)));
        }
        return pages;
    }

    private static void collectSubtreeDfs(WikiArticle root, Map<String, List<WikiArticle>> childrenMap, List<WikiArticle> out) {
        out.add(root);
        for (WikiArticle child : childrenMap.getOrDefault(root.id(), List.of())) {
            collectSubtreeDfs(child, childrenMap, out);
        }
    }

    private static List<StarPlacement> buildPlanarPagePlacements(WikiArticle centerAnchor, List<WikiArticle> slice) {
        List<StarPlacement> placements = new ArrayList<>(slice.size() + 1);
        placements.add(new StarPlacement(centerAnchor, 0, 0f, 0f, null));
        if (slice.isEmpty()) return placements;

        Set<String> sliceIds = new LinkedHashSet<>();
        sliceIds.add(centerAnchor.id());
        for (WikiArticle a : slice) sliceIds.add(a.id());

        Map<String, String> parentOf = new LinkedHashMap<>();
        Map<String, List<WikiArticle>> childrenMap = new LinkedHashMap<>();
        for (WikiArticle a : slice) {
            String pId = resolveVisibleParentInSlice(a, centerAnchor.id(), sliceIds);
            // Guard against cycles
            if (pId.equals(a.id())) pId = centerAnchor.id();
            parentOf.put(a.id(), pId);
            childrenMap.computeIfAbsent(pId, k -> new ArrayList<>()).add(a);
        }

        // Compute exact tree depths from centerAnchor
        Map<String, Integer> depthMap = new LinkedHashMap<>();
        depthMap.put(centerAnchor.id(), 0);
        int maxDepth = computeTreeDepthsDfs(centerAnchor.id(), 0, childrenMap, depthMap);

        // Special Case: Pure radial starburst (maxDepth == 1, all stars connect directly to centerAnchor)
        // Stagger stars cleanly across Rings 1, 2, 3 at unique angles -> 100% non-overlapping radial rays!
        if (maxDepth <= 1) {
            List<WikiArticle> direct = childrenMap.getOrDefault(centerAnchor.id(), slice);
            int n = direct.size();
            for (int i = 0; i < n; i++) {
                WikiArticle art = direct.get(i);
                double angle = -Math.PI / 2.0 + (i * Math.PI * 2.0 / n);
                int ringIdx = (n <= 4) ? 1 : ((i % 3) + 1);
                float r = switch (ringIdx) {
                    case 1 -> 0.36f;
                    case 2 -> 0.66f;
                    default -> 0.93f;
                };
                placements.add(new StarPlacement(art, ringIdx, (float) (Math.cos(angle) * r), (float) (Math.sin(angle) * r), centerAnchor.id()));
            }
            return placements;
        }

        // General Tree Case: Planar Bottom-Up Radial Sector Layout
        // 1. Compute leaf counts for every subtree
        Map<String, Integer> leafCounts = new LinkedHashMap<>();
        computeLeafCountsDfs(centerAnchor.id(), childrenMap, leafCounts);

        List<WikiArticle> topBranches = childrenMap.getOrDefault(centerAnchor.id(), List.of());
        int maxBranchLeaves = 1;
        int sumTopLeaves = 0;
        for (WikiArticle tb : topBranches) {
            int lc = leafCounts.getOrDefault(tb.id(), 1);
            maxBranchLeaves = Math.max(maxBranchLeaves, lc);
            sumTopLeaves += lc;
        }

        // When multiple branches share a page, cap each branch <= 86 deg so chords never cross parent rings;
        // when a single branch owns the whole page, give it a spacious 220 deg constellation arc!
        double singleBranchMaxSpan = (topBranches.size() == 1) ? (Math.PI * 1.22) : (Math.PI * 0.48);
        int effectiveTotalSlots = Math.max(sumTopLeaves + topBranches.size(),
                (int) Math.ceil(maxBranchLeaves * (Math.PI * 2.0 / singleBranchMaxSpan)));

        Map<String, Double> angleMap = new LinkedHashMap<>();
        double fullCircle = Math.PI * 2.0;
        double cursorAngle = -Math.PI / 2.0;
        double gapAngle = (fullCircle - (sumTopLeaves * (fullCircle / effectiveTotalSlots))) / Math.max(1, topBranches.size());

        for (WikiArticle tb : topBranches) {
            int lc = leafCounts.getOrDefault(tb.id(), 1);
            double span = lc * (fullCircle / effectiveTotalSlots);
            assignSubtreeAnglesPlanar(tb, cursorAngle, cursorAngle + span, childrenMap, leafCounts, angleMap);
            cursorAngle += span + gapAngle;
        }

        // Emit StarPlacements with strictly monotonic depth radii
        for (WikiArticle art : slice) {
            int d = depthMap.getOrDefault(art.id(), 1);
            double ang = angleMap.getOrDefault(art.id(), -Math.PI / 2.0);
            float r = computeMonotonicRadius(d, maxDepth);
            int ringIdx = (r < 0.50f) ? 1 : ((r < 0.79f) ? 2 : 3);
            String pId = parentOf.getOrDefault(art.id(), centerAnchor.id());
            placements.add(new StarPlacement(art, ringIdx, (float) (Math.cos(ang) * r), (float) (Math.sin(ang) * r), pId));
        }

        return placements;
    }

    private static int computeTreeDepthsDfs(String nodeId, int depth, Map<String, List<WikiArticle>> childrenMap, Map<String, Integer> depthMap) {
        int maxD = depth;
        for (WikiArticle child : childrenMap.getOrDefault(nodeId, List.of())) {
            if (!depthMap.containsKey(child.id())) {
                depthMap.put(child.id(), depth + 1);
                maxD = Math.max(maxD, computeTreeDepthsDfs(child.id(), depth + 1, childrenMap, depthMap));
            }
        }
        return maxD;
    }

    private static int computeLeafCountsDfs(String nodeId, Map<String, List<WikiArticle>> childrenMap, Map<String, Integer> leafCounts) {
        List<WikiArticle> kids = childrenMap.getOrDefault(nodeId, List.of());
        if (kids.isEmpty()) {
            leafCounts.put(nodeId, 1);
            return 1;
        }
        int sum = 0;
        for (WikiArticle k : kids) {
            sum += computeLeafCountsDfs(k.id(), childrenMap, leafCounts);
        }
        leafCounts.put(nodeId, Math.max(1, sum));
        return Math.max(1, sum);
    }

    private static double assignSubtreeAnglesPlanar(
            WikiArticle node,
            double wedgeStart,
            double wedgeEnd,
            Map<String, List<WikiArticle>> childrenMap,
            Map<String, Integer> leafCounts,
            Map<String, Double> angleMap
    ) {
        List<WikiArticle> kids = childrenMap.getOrDefault(node.id(), List.of());
        if (kids.isEmpty()) {
            double mid = 0.5 * (wedgeStart + wedgeEnd);
            angleMap.put(node.id(), mid);
            return mid;
        }
        if (kids.size() == 1) {
            // Single-child chain curves gently across its private angular sector (like a constellation arc)
            // so deep chains never bunch up along one straight stick and never cross neighbor wedges!
            double span = wedgeEnd - wedgeStart;
            double myAng = wedgeStart + span * 0.22;
            assignSubtreeAnglesPlanar(kids.get(0), wedgeStart + span * 0.28, wedgeEnd, childrenMap, leafCounts, angleMap);
            angleMap.put(node.id(), myAng);
            return myAng;
        }

        int totalLeaves = leafCounts.getOrDefault(node.id(), kids.size());
        double cur = wedgeStart;
        double firstChildAng = 0;
        double lastChildAng = 0;

        for (int i = 0; i < kids.size(); i++) {
            WikiArticle child = kids.get(i);
            int lc = leafCounts.getOrDefault(child.id(), 1);
            double subSpan = (wedgeEnd - wedgeStart) * ((double) lc / totalLeaves);
            double cAng = assignSubtreeAnglesPlanar(child, cur, cur + subSpan, childrenMap, leafCounts, angleMap);
            if (i == 0) firstChildAng = cAng;
            if (i == kids.size() - 1) lastChildAng = cAng;
            cur += subSpan;
        }

        double parentMid = 0.5 * (firstChildAng + lastChildAng);
        angleMap.put(node.id(), parentMid);
        return parentMid;
    }

    private static float computeMonotonicRadius(int depth, int maxDepth) {
        if (depth <= 0) return 0f;
        if (maxDepth == 2) {
            return depth == 1 ? 0.42f : 0.86f;
        }
        if (maxDepth == 3) {
            return switch (depth) {
                case 1 -> 0.36f;
                case 2 -> 0.66f;
                default -> 0.94f;
            };
        }
        return 0.28f + 0.66f * ((float) (depth - 1) / (maxDepth - 1));
    }

    private static String resolveVisibleParentInSlice(WikiArticle node, String anchorId, Set<String> pageIds) {
        String curr = node.prerequisiteId();
        int guard = 0;
        while (curr != null && guard < 8) {
            if (pageIds.contains(curr)) {
                return curr;
            }
            WikiArticle p = getArticle(curr);
            curr = (p != null) ? p.prerequisiteId() : null;
            guard++;
        }
        return anchorId;
    }

    // =========================================================================
    // WIKI CROSS-LINKING, ITEM LOOKUP & SUB-FOLDER HELPERS
    // =========================================================================

    @Nullable
    public static WikiArticle resolveWikiLink(String rawLink, CodexPlayerData data) {
        if (rawLink == null || rawLink.isBlank()) return null;
        ensureInitialized();
        String clean = rawLink.trim();
        int pipe = clean.indexOf('|');
        if (pipe > 0) {
            clean = clean.substring(0, pipe).trim();
        }

        // 1. Direct ID match
        WikiArticle byId = ARTICLES_BY_ID.get(clean.toLowerCase(Locale.ROOT).replace(' ', '_'));
        if (byId != null && canReadArticle(byId, data)) return byId;

        String lower = clean.toLowerCase(Locale.ROOT);

        // 2. Exact title match
        for (WikiArticle a : ALL_ARTICLES) {
            if (!canReadArticle(a, data)) continue;
            if (a.title().equalsIgnoreCase(clean)) return a;
        }

        // 3. Substring title match (prefer shorter specific titles over hub names)
        WikiArticle best = null;
        for (WikiArticle a : ALL_ARTICLES) {
            if (!canReadArticle(a, data)) continue;
            String tLower = a.title().toLowerCase(Locale.ROOT);
            if (tLower.contains(lower) || lower.contains(tLower)) {
                if (tLower.length() >= 4 && (best == null || a.title().length() < best.title().length())) {
                    best = a;
                }
            }
        }
        return best;
    }

    @Nullable
    public static WikiArticle findArticleForItem(ItemStack stack, CodexPlayerData data) {
        if (stack == null || stack.isEmpty()) return null;
        ensureInitialized();

        // 1. Exact icon match on non-hub standard articles
        for (WikiArticle a : ALL_ARTICLES) {
            if (a.isLoreEntry() || a.isParentHub() || !canReadArticle(a, data)) continue;
            if (!a.icon().isEmpty() && a.icon().getItem() == stack.getItem()) {
                return a;
            }
        }

        // 2. Check CodexCraftingLockHandler item->node mapping
        CodexNode lockNode = CodexCraftingLockHandler.getRequiredNodeForStack(stack);
        if (lockNode != null) {
            WikiArticle mapped = ARTICLES_BY_ID.get(lockNode.id);
            if (mapped != null && canReadArticle(mapped, data)) return mapped;
        }

        // 3. Fallback by item display name
        return resolveWikiLink(stack.getHoverName().getString(), data);
    }

    public static List<WikiArticle> getRelatedArticles(WikiArticle current, CodexPlayerData data, int limit) {
        if (current == null) return List.of();
        ensureInitialized();

        Set<WikiArticle> related = new LinkedHashSet<>();

        // 1. Prerequisite parent
        if (current.prerequisiteId() != null) {
            WikiArticle parent = ARTICLES_BY_ID.get(current.prerequisiteId());
            if (parent != null && canReadArticle(parent, data)) {
                related.add(parent);
            }
        }

        // 2. Direct child articles
        for (WikiArticle candidate : ALL_ARTICLES) {
            if (related.size() >= limit) break;
            if (current.id().equals(candidate.prerequisiteId()) && canReadArticle(candidate, data)) {
                related.add(candidate);
            }
        }

        // 3. Cross-category wiki mentions (solves overlapping chapters cleanly!)
        String bodyLower = (current.title() + " " + current.summary() + " " + current.content()).toLowerCase(Locale.ROOT);
        for (WikiArticle candidate : ALL_ARTICLES) {
            if (related.size() >= limit) break;
            if (candidate.id().equals(current.id()) || candidate.isParentHub() || candidate.isLoreEntry()) continue;
            if (!canReadArticle(candidate, data)) continue;

            // Prioritize cross-category overlaps first!
            if (!candidate.category().equals(current.category())) {
                String titleKey = candidate.title().toLowerCase(Locale.ROOT);
                int ampIdx = titleKey.indexOf('&');
                String primaryTerm = (ampIdx > 3 ? titleKey.substring(0, ampIdx) : titleKey).trim();
                if (primaryTerm.length() >= 5 && bodyLower.contains(primaryTerm)) {
                    related.add(candidate);
                }
            }
        }

        // 4. If this is a Lore entry, also cross-link relevant Astral/Magic guides mentioned in the text
        if (current.isLoreEntry()) {
            for (WikiArticle candidate : getArticlesForCategory(CAT_MAGIC)) {
                if (related.size() >= limit) break;
                if (candidate.isParentHub()) continue;
                String primary = candidate.title().split("&")[0].trim().toLowerCase(Locale.ROOT);
                if (primary.length() >= 5 && bodyLower.contains(primary)) {
                    related.add(candidate);
                }
            }
        }

        List<WikiArticle> out = new ArrayList<>(related);
        return out.size() > limit ? out.subList(0, limit) : out;
    }

    private static String classifySubFolder(CodexNode node) {
        String id = node.id;
        String prereq = node.prerequisiteId != null ? node.prerequisiteId : "";

        return switch (node.category) {
            case CAT_GETTING_STARTED -> "Foundations & Primer";
            case CAT_MATERIALS -> {
                if (id.contains("crystal") || id.contains("blessing")) yield "Crystals & Geodes";
                if (id.contains("ore") || id.contains("arcanite") || id.contains("viscanite")) yield "Ores & Metallurgy";
                if (id.contains("fauna") || id.contains("amber") || id.contains("glass")) yield "Organic & Glassworking";
                yield "Materials Overview";
            }
            case CAT_MATERIA -> "Essences & Logistics";
            case CAT_MACHINERY -> {
                if (id.contains("anchor") || id.contains("bouncepad") || id.contains("vehicle")) yield "Gravity & Kinetics";
                yield "Workstations & Crafters";
            }
            case CAT_MULTIBLOCKS -> {
                if (id.contains("astral") || id.contains("altar") || id.contains("observatory")) yield "Astral Structures";
                yield "Arcane & Reactor Multiblocks";
            }
            case CAT_ENVIRONMENT -> {
                if ("env_flora".equals(id) || "env_flora".equals(prereq)
                        || id.contains("tree") || id.contains("willow") || id.contains("mangrove")
                        || id.contains("rose") || id.contains("blossom")) {
                    yield "Botanical Flora";
                }
                if ("env_fauna".equals(id) || "env_fauna".equals(prereq)
                        || "env_cryo_stalker".equals(prereq) || "env_grot".equals(prereq)) {
                    yield "Fauna Bestiary";
                }
                if ("env_biomes".equals(id) || "env_biomes".equals(prereq) || prereq.startsWith("env_biome_")
                        || prereq.equals("env_storm_swept_icebergs") || prereq.equals("env_spore_glazed_pack")
                        || prereq.equals("env_mirage_glacier") || prereq.equals("env_oasis_floes")
                        || prereq.equals("env_dust_crusted_bergs") || prereq.equals("env_blood_ice_shallows")
                        || prereq.equals("env_astral_skerries") || prereq.equals("env_aura_glazed_peak")
                        || prereq.equals("env_silver_pine_taiga") || prereq.equals("env_cragged_scree")
                        || prereq.equals("env_shaded_ridge") || prereq.equals("env_materia_blessing")) {
                    yield "Biomes & Regional Wonders";
                }
                yield "World Overview";
            }
            case CAT_MAGIC -> {
                if (id.startsWith("spell") || "magic_spellcrafting".equals(id)
                        || "magic_spellcrafting".equals(prereq) || id.contains("autocast")) {
                    yield "Spellcrafting & Glyphs";
                }
                if (id.startsWith("astral") || "magic_astral".equals(id) || "magic_astral".equals(prereq)
                        || id.contains("glowpeg") || id.contains("optic") || id.contains("starlight")) {
                    yield "Astral Magic & Optics";
                }
                yield "Rituals, Alchemy & Arcana";
            }
            default -> "General Articles";
        };
    }

    private static int resolveBranchColor(String category, String subFolder, String id) {
        if (CAT_ENVIRONMENT.equals(category)) {
            return switch (subFolder) {
                case "Botanical Flora" -> 0xFF34D399;
                case "Fauna Bestiary" -> 0xFFF97316;
                case "Biomes & Regional Wonders" -> 0xFF38BDF8;
                default -> 0xFF38F25B;
            };
        }
        if (CAT_MAGIC.equals(category)) {
            return switch (subFolder) {
                case "Spellcrafting & Glyphs" -> 0xFF38BDF8;
                case "Astral Magic & Optics" -> 0xFFFBBF24;
                default -> 0xFFE879F9;
            };
        }
        if (CAT_MATERIALS.equals(category)) {
            if (subFolder.contains("Crystals")) return 0xFF60A5FA;
            if (subFolder.contains("Organic")) return 0xFFFBBF24;
            return 0xFFFFA500;
        }
        if (CAT_MACHINERY.equals(category) && subFolder.contains("Gravity")) {
            return 0xFFFB7185;
        }
        return getCategoryColor(category);
    }

    private static List<String> resolveMobEntityIds(CodexNode node) {
        if (!CAT_ENVIRONMENT.equals(node.category)) {
            return List.of();
        }
        // Only gate individual creature entries under Fauna Bestiary (keep gear/overview articles open!)
        if (!"env_fauna".equals(node.prerequisiteId)) {
            return List.of();
        }
        if ("env_ovis_species".equals(node.id)) {
            return List.of(
                    "entropica:rime_back_ovis",
                    "entropica:overgrowth_ovis",
                    "entropica:patina_ovis"
            );
        }
        if (node.id.startsWith("env_")) {
            String entityPath = node.id.substring(4);
            ResourceLocation entityLoc = ResourceLocation.fromNamespaceAndPath("entropica", entityPath);
            if (BuiltInRegistries.ENTITY_TYPE.containsKey(entityLoc) || !entityPath.isEmpty()) {
                return List.of(entityLoc.toString());
            }
        }
        return List.of();
    }

    private static String extractLoreSummary(CelestialJournalData.JournalVolume vol, CelestialJournalData.JournalEntry entry) {
        for (CelestialJournalData.EntryBlock block : entry.blocks()) {
            if (block.text() != null && !block.text().isBlank()) {
                String clean = block.text().replace("**", "").replace("*", "").trim();
                if (clean.length() > 95) {
                    clean = clean.substring(0, 92) + "...";
                }
                return clean;
            }
        }
        return vol.title() + " — " + vol.author();
    }

    private static String flattenLoreText(CelestialJournalData.JournalEntry entry) {
        StringBuilder sb = new StringBuilder();
        for (CelestialJournalData.EntryBlock block : entry.blocks()) {
            if (block.text() != null && !block.text().isBlank()) {
                sb.append(block.text()).append('\n');
            }
        }
        return sb.toString();
    }
}
