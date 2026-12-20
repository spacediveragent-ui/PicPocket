package com.picpocket.app.domain

/**
 * Authoritative catalog containing the 5 in-depth launch vertical agents
 * plus the 10 queued Coming Soon roadmap verticals.
 */
object VerticalCatalog {

    const val ID_FOOD = "food"
    const val ID_PORTRAIT = "portrait"
    const val ID_REAL_ESTATE = "real_estate"
    const val ID_PRODUCT = "product"
    const val ID_APPAREL = "apparel"
    const val ID_EVERYDAY = "everyday"

    val foodBlueprint = VerticalBlueprint(
        id = ID_FOOD,
        title = "Food & Culinary",
        shortTitle = "Food",
        tagline = "Appetizing depth, zero glare, clean tables.",
        audience = "Restaurants, cafes, cloud kitchens, street food stalls",
        category = VerticalCategory.BUSINESS,
        status = VerticalStatus.ACTIVE,
        opticalProfile = "2× telephoto • -0.3 EV • Flash OFF",
        defaultZoom = 2.0f,
        minRecommendedZoom = 1.5f,
        maxRecommendedZoom = 3.0f,
        defaultEvBias = -0.3f,
        flashPolicy = FlashPolicy.FORCE_OFF,
        overlayGuideType = OverlayGuideType.FOOD_HYBRID,
        defaultAngleTarget = AngleTarget(
            name = "45° Hero",
            targetPitchDeg = 45f,
            pitchToleranceDeg = 8f,
            rollToleranceDeg = 5f
        ),
        subArchetypes = listOf(
            SubArchetypeRule(
                id = "flatlay",
                label = "Flatlay Spread",
                preferredAngle = "90° Overhead",
                targetPitchDeg = 88f,
                recommendedZoom = 1.2f,
                evBias = -0.3f,
                proTip = "Hold parallel to the table and step slightly right so your phone casts zero shadow."
            ),
            SubArchetypeRule(
                id = "tall_hero",
                label = "Stacked Hero",
                preferredAngle = "15° Eye-Level",
                targetPitchDeg = 12f,
                recommendedZoom = 2.2f,
                evBias = -0.4f,
                proTip = "Drop low to show layers, bun height, garnish silhouette, and sauce drips."
            ),
            SubArchetypeRule(
                id = "glossy",
                label = "Glossy / Liquid",
                preferredAngle = "40° Three-Quarter",
                targetPitchDeg = 40f,
                recommendedZoom = 2.0f,
                evBias = -0.6f,
                proTip = "Rotate plate until window light skims from the side to avoid white oil glare."
            ),
            SubArchetypeRule(
                id = "textured",
                label = "Rustic Texture",
                preferredAngle = "45° Side-Lit",
                targetPitchDeg = 45f,
                recommendedZoom = 2.0f,
                evBias = -0.3f,
                proTip = "Use side light to carve crust char, flaky pastry layers, and crisp greens."
            ),
            SubArchetypeRule(
                id = "stall",
                label = "Street Stall",
                preferredAngle = "35° Isolated",
                targetPitchDeg = 35f,
                recommendedZoom = 2.6f,
                evBias = -0.4f,
                proTip = "Step back and use longer zoom to compress busy counter clutter out of the frame."
            )
        ),
        clutterChecks = listOf(
            "Phone shadow crossing the dish",
            "Oil slick or glossy bowl specular glare",
            "Crumpled napkins, ketchup packets, or stray cutlery",
            "Half-empty plastic cups or messy rim smudges"
        ),
        auditCriteria = listOf(
            "Angle & Geometry",
            "Lighting Direction",
            "Sharpness & Focus",
            "Appetizing Color / WB",
            "Table Cleanliness"
        ),
        exportPresets = listOf(
            ExportCropPreset("delivery", "Delivery", "4:3", 4f, 3f),
            ExportCropPreset("menu_hero", "Menu Hero", "16:9", 16f, 9f),
            ExportCropPreset("social_feed", "Feed", "4:5", 4f, 5f),
            ExportCropPreset("story", "Story", "9:16", 9f, 16f)
        ),
        colorTune = VerticalColorTune(
            warmthOffset = 0.045f,
            contrastMultiplier = 1.09f,
            saturationMultiplier = 1.12f,
            brightnessOffset = 4f
        ),
        aiSystemRole = "You are a Michelin-star commercial food photographer directing a phone camera. Classify the dish archetype (Flatlay Spread, Stacked Hero, Glossy / Liquid, Rustic Texture, or Street Stall), judge lighting direction (side/back light preferred over harsh overhead or front light), catch phone shadows, oil glare, yellow-green restaurant lighting casts, and messy table clutter. Give ONE concrete physical micro-move (e.g., 'Rotate plate 90 degrees so light hits from the left' or 'Drop camera lower to eye level'). Prefer 2x-3x lens compression when possible and -0.3 to -0.7 EV to protect sauce highlights.",
        highlightClipThresholdPct = 7.0f
    )

    val portraitBlueprint = VerticalBlueprint(
        id = ID_PORTRAIT,
        title = "Personal Portrait",
        shortTitle = "Portrait",
        tagline = "Flattering optics, natural light, confident framing.",
        audience = "Founders, creators, professionals, dating & social profiles",
        category = VerticalCategory.LIFESTYLE,
        status = VerticalStatus.ACTIVE,
        opticalProfile = "2×–3× lens • 0° eye-line • Flash OFF",
        defaultZoom = 2.0f,
        minRecommendedZoom = 1.8f,
        maxRecommendedZoom = 3.0f,
        defaultEvBias = 0.0f,
        flashPolicy = FlashPolicy.FORCE_OFF,
        overlayGuideType = OverlayGuideType.PORTRAIT_EYELINE,
        defaultAngleTarget = AngleTarget(
            name = "0° Eye-Level",
            targetPitchDeg = 0f,
            pitchToleranceDeg = 6f,
            rollToleranceDeg = 4f
        ),
        subArchetypes = listOf(
            SubArchetypeRule(
                id = "headshot",
                label = "Headshot",
                preferredAngle = "0° Eye-Line",
                targetPitchDeg = 0f,
                recommendedZoom = 2.5f,
                evBias = 0.0f,
                proTip = "Step back for 2.5× zoom so facial proportions stay natural and flattering."
            ),
            SubArchetypeRule(
                id = "editorial",
                label = "Editorial",
                preferredAngle = "0° Subtle Off-Center",
                targetPitchDeg = 0f,
                recommendedZoom = 2.0f,
                evBias = -0.2f,
                proTip = "Angle 45° toward a soft window so one side of the face has gentle depth."
            ),
            SubArchetypeRule(
                id = "creator",
                label = "Creator Vertical",
                preferredAngle = "0° Chest-Up",
                targetPitchDeg = 0f,
                recommendedZoom = 2.0f,
                evBias = 0.0f,
                proTip = "Leave clean headroom above the eyes for titles and social UI overlays."
            ),
            SubArchetypeRule(
                id = "full_body",
                label = "Full-Body",
                preferredAngle = "0° Hip-Level",
                targetPitchDeg = 0f,
                recommendedZoom = 1.8f,
                evBias = 0.0f,
                proTip = "Lower the camera to chest/waist height so legs look proportional, not foreshortened."
            ),
            SubArchetypeRule(
                id = "couple",
                label = "Couple / Duo",
                preferredAngle = "0° Level",
                targetPitchDeg = 0f,
                recommendedZoom = 1.8f,
                evBias = 0.0f,
                proTip = "Keep both faces on the same distance plane so eyes stay equally tack-sharp."
            )
        ),
        clutterChecks = listOf(
            "Poles, branches, or doorframes growing behind the head",
            "Harsh overhead shadows under eyes (raccoon eyes)",
            "Wide-angle lens proximity distorting facial proportions",
            "Cramped or excessive headroom cutting off ears/shoulders"
        ),
        auditCriteria = listOf(
            "Eye-Line & Framing",
            "Facial Lighting",
            "Eye Sharpness",
            "Natural Skin Tone",
            "Clean Background"
        ),
        exportPresets = listOf(
            ExportCropPreset("avatar", "Avatar", "1:1", 1f, 1f),
            ExportCropPreset("editorial", "Editorial", "4:5", 4f, 5f),
            ExportCropPreset("banner", "Web Hero", "16:9", 16f, 9f),
            ExportCropPreset("story", "Reel/Story", "9:16", 9f, 16f)
        ),
        colorTune = VerticalColorTune(
            warmthOffset = 0.02f,
            contrastMultiplier = 1.05f,
            saturationMultiplier = 1.03f,
            brightnessOffset = 5f
        ),
        aiSystemRole = "You are a celebrity & executive portrait photographer directing a smartphone camera. Classify the portrait type (Headshot, Editorial, Creator Vertical, Full-Body, or Couple / Duo). Strictly enforce flattering 2x-3x lens distance (flag close wide-angle distortion). Check catchlights in eyes, harsh overhead eye-socket shadows, skin-tone color balance, headroom, and distracting objects behind the head. Give ONE concise, kind physical direction (e.g., 'Turn face slightly toward the window and step back two paces')."
    )

    val realEstateBlueprint = VerticalBlueprint(
        id = ID_REAL_ESTATE,
        title = "Real Estate & Interiors",
        shortTitle = "Real Estate",
        tagline = "Dead-straight walls, bright balanced rooms.",
        audience = "Agents, Airbnb hosts, hotels, architects, interior designers",
        category = VerticalCategory.BUSINESS,
        status = VerticalStatus.ACTIVE,
        opticalProfile = "0.5×–1× wide • 0° plumb lock • Auto HDR",
        defaultZoom = 0.7f,
        minRecommendedZoom = 0.5f,
        maxRecommendedZoom = 1.2f,
        defaultEvBias = 0.0f,
        flashPolicy = FlashPolicy.AUTO_BALANCED,
        overlayGuideType = OverlayGuideType.REAL_ESTATE_VERTICALS,
        defaultAngleTarget = AngleTarget(
            name = "0° Straight Vertical",
            targetPitchDeg = 0f,
            pitchToleranceDeg = 3.5f,
            rollToleranceDeg = 2.5f
        ),
        subArchetypes = listOf(
            SubArchetypeRule(
                id = "wide_hero",
                label = "Room Hero",
                preferredAngle = "0° Plumb Corner",
                targetPitchDeg = 0f,
                recommendedZoom = 0.65f,
                evBias = 0.0f,
                proTip = "Stand in the doorway or corner at chest height and lock pitch to 0.0° for straight walls."
            ),
            SubArchetypeRule(
                id = "kitchen_bath",
                label = "Kitchen / Bath",
                preferredAngle = "0° Level",
                targetPitchDeg = 0f,
                recommendedZoom = 0.75f,
                evBias = -0.2f,
                proTip = "Clear sponges, dish soap, and cords off countertops; shoot slightly across the island."
            ),
            SubArchetypeRule(
                id = "exterior",
                label = "Exterior Facade",
                preferredAngle = "0° Slight Wide",
                targetPitchDeg = 0f,
                recommendedZoom = 1.0f,
                evBias = -0.2f,
                proTip = "Back up across the street so the roofline stays level without tilting the phone upward."
            ),
            SubArchetypeRule(
                id = "vignette",
                label = "Detail Vignette",
                preferredAngle = "0° Compressed",
                targetPitchDeg = 0f,
                recommendedZoom = 2.0f,
                evBias = 0.0f,
                proTip = "Frame one signature corner—chair, lamp, artwork—to convey lifestyle mood."
            ),
            SubArchetypeRule(
                id = "small_space",
                label = "Tight Space",
                preferredAngle = "0° Ultra-Wide",
                targetPitchDeg = 0f,
                recommendedZoom = 0.6f,
                evBias = 0.2f,
                proTip = "Hold strictly vertical—even 5° tilt makes small bathrooms curve inward."
            )
        ),
        clutterChecks = listOf(
            "Converging/tilting doorframes or wall edges",
            "Blown-out white windows losing exterior view",
            "Tangled power cords, trash bins, laundry, or remotes",
            "Photographer reflection inside bathroom mirrors"
        ),
        auditCriteria = listOf(
            "Vertical Wall Straightness",
            "Window / Shadow Balance",
            "Corner-to-Corner Sharpness",
            "Neutral White Walls",
            "Room Staging & Clutter"
        ),
        exportPresets = listOf(
            ExportCropPreset("mls", "MLS", "3:2", 3f, 2f),
            ExportCropPreset("airbnb", "Airbnb Hero", "16:9", 16f, 9f),
            ExportCropPreset("listing", "Listing", "4:3", 4f, 3f),
            ExportCropPreset("tour", "Vertical Tour", "9:16", 9f, 16f)
        ),
        colorTune = VerticalColorTune(
            warmthOffset = 0.0f,
            contrastMultiplier = 1.07f,
            saturationMultiplier = 1.02f,
            brightnessOffset = 8f
        ),
        aiSystemRole = "You are an architectural & luxury real estate photographer directing a smartphone. Classify the scene (Room Hero, Kitchen / Bath, Exterior Facade, Detail Vignette, or Tight Space). Obsess over dead-straight vertical wall/doorframe lines (0 degree pitch/roll!), dynamic range balance between bright windows and dark interiors, neutral white wall color (no orange tungsten cast), mirror reflections, and staging clutter (cords, bins, bottles, magnets, toilet lids). Give ONE crisp actionable instruction to improve the listing photo.",
        minLumaTarget = 85f,
        maxLumaTarget = 205f
    )

    val productBlueprint = VerticalBlueprint(
        id = ID_PRODUCT,
        title = "Product & E-Commerce",
        shortTitle = "Product",
        tagline = "True colors, crisp edges, zero harsh glare.",
        audience = "Online sellers, Amazon, Etsy, Shopify, craft & gift stores",
        category = VerticalCategory.BUSINESS,
        status = VerticalStatus.ACTIVE,
        opticalProfile = "2× telephoto • -0.5 EV • True WB",
        defaultZoom = 2.0f,
        minRecommendedZoom = 1.8f,
        maxRecommendedZoom = 3.0f,
        defaultEvBias = -0.5f,
        flashPolicy = FlashPolicy.FORCE_OFF,
        overlayGuideType = OverlayGuideType.PRODUCT_STAGE,
        defaultAngleTarget = AngleTarget(
            name = "20° Commercial 3/4",
            targetPitchDeg = 20f,
            pitchToleranceDeg = 10f,
            rollToleranceDeg = 4f
        ),
        subArchetypes = listOf(
            SubArchetypeRule(
                id = "hero_34",
                label = "3/4 Hero Shot",
                preferredAngle = "20° Elevated",
                targetPitchDeg = 20f,
                recommendedZoom = 2.0f,
                evBias = -0.4f,
                proTip = "Turn product 30° so both front label and side depth read clearly."
            ),
            SubArchetypeRule(
                id = "flatlay_kit",
                label = "Flatlay Kit",
                preferredAngle = "90° Overhead",
                targetPitchDeg = 88f,
                recommendedZoom = 1.4f,
                evBias = -0.3f,
                proTip = "Align items with even outer breathing room so square crops never clip edges."
            ),
            SubArchetypeRule(
                id = "macro",
                label = "Macro Detail",
                preferredAngle = "15° Close-Up",
                targetPitchDeg = 15f,
                recommendedZoom = 2.5f,
                evBias = -0.4f,
                proTip = "Brace elbows against your ribs so fine engraving, stitching, or beads stay razor sharp."
            ),
            SubArchetypeRule(
                id = "packaging",
                label = "Packaging / Box",
                preferredAngle = "0° Dead-Center",
                targetPitchDeg = 0f,
                recommendedZoom = 2.0f,
                evBias = -0.3f,
                proTip = "Shoot straight-on with 2× lens so box edges stay parallel, not trapezoidal."
            ),
            SubArchetypeRule(
                id = "reflective",
                label = "Glass / Metal",
                preferredAngle = "10° Controlled",
                targetPitchDeg = 10f,
                recommendedZoom = 2.2f,
                evBias = -0.6f,
                proTip = "Move out of direct bulbs so glossy surfaces catch soft side reflections, not phone outlines."
            )
        ),
        clutterChecks = listOf(
            "Specular white glare washing out labels or glass",
            "Dust specks, fingerprints, or crooked product alignment",
            "Uneven or distracting busy tabletop edges",
            "Color cast distorting the true product shade"
        ),
        auditCriteria = listOf(
            "Label & Edge Geometry",
            "Glare & Reflection Control",
            "Surface Sharpness",
            "True Color Fidelity",
            "Backdrop Cleanliness"
        ),
        exportPresets = listOf(
            ExportCropPreset("marketplace", "Amazon", "1:1", 1f, 1f),
            ExportCropPreset("pdp", "Product", "4:5", 4f, 5f),
            ExportCropPreset("banner", "Store Hero", "16:9", 16f, 9f),
            ExportCropPreset("story", "Promo", "9:16", 9f, 16f)
        ),
        colorTune = VerticalColorTune(
            warmthOffset = 0.0f,
            contrastMultiplier = 1.08f,
            saturationMultiplier = 1.04f,
            brightnessOffset = 4f
        ),
        aiSystemRole = "You are a studio commercial product photographer for luxury e-commerce brands. Classify the shot (3/4 Hero Shot, Flatlay Kit, Macro Detail, Packaging / Box, or Glass / Metal). Prioritize accurate undistorted geometry (2x telephoto), neutral true-to-life white balance so buyers see the real color, clean glare/reflection control, sharp readable labels, and dust/edge-clutter-free staging. Give ONE concise practical fix."
    )

    val apparelBlueprint = VerticalBlueprint(
        id = ID_APPAREL,
        title = "Apparel & Fashion",
        shortTitle = "Apparel",
        tagline = "Crisp silhouettes, honest fabric tone, clean plumb.",
        audience = "Clothing boutiques, thrift resellers, designers, stylists",
        category = VerticalCategory.CREATIVE,
        status = VerticalStatus.ACTIVE,
        opticalProfile = "1.5×–2× lens • Hip-level plumb • True fabric WB",
        defaultZoom = 1.8f,
        minRecommendedZoom = 1.4f,
        maxRecommendedZoom = 2.5f,
        defaultEvBias = -0.2f,
        flashPolicy = FlashPolicy.FORCE_OFF,
        overlayGuideType = OverlayGuideType.APPAREL_PLUMB,
        defaultAngleTarget = AngleTarget(
            name = "0° Plumb Lookbook",
            targetPitchDeg = 0f,
            pitchToleranceDeg = 5f,
            rollToleranceDeg = 3.5f
        ),
        subArchetypes = listOf(
            SubArchetypeRule(
                id = "lookbook",
                label = "Full Lookbook",
                preferredAngle = "0° Hip-Level",
                targetPitchDeg = 0f,
                recommendedZoom = 1.8f,
                evBias = -0.2f,
                proTip = "Hold phone at waist/hip level and keep it upright so outfits read tall and true to fit."
            ),
            SubArchetypeRule(
                id = "garment_flatlay",
                label = "Garment Flatlay",
                preferredAngle = "90° Overhead",
                targetPitchDeg = 88f,
                recommendedZoom = 1.2f,
                evBias = -0.2f,
                proTip = "Smooth sleeves symmetrically and stand directly over the center to avoid skew."
            ),
            SubArchetypeRule(
                id = "hanger",
                label = "Hanger Shot",
                preferredAngle = "0° Chest-Level",
                targetPitchDeg = 0f,
                recommendedZoom = 2.0f,
                evBias = -0.1f,
                proTip = "Hang against a matte neutral wall with window light grazing diagonally to show drape."
            ),
            SubArchetypeRule(
                id = "fabric",
                label = "Fabric Weave",
                preferredAngle = "25° Raking Light",
                targetPitchDeg = 25f,
                recommendedZoom = 2.5f,
                evBias = -0.3f,
                proTip = "Use side light so knit, linen, denim, or embroidery texture clearly shows."
            ),
            SubArchetypeRule(
                id = "footwear",
                label = "Footwear / Acc.",
                preferredAngle = "15° Low Hero",
                targetPitchDeg = 15f,
                recommendedZoom = 2.0f,
                evBias = -0.2f,
                proTip = "Angle the front shoe 30° toward the lens and tuck messy laces cleanly inside."
            )
        ),
        clutterChecks = listOf(
            "Visible price tags, crooked hangers, or wrinkled hems",
            "High camera angle shrinking legs/garment silhouette",
            "Cluttered shop racks competing behind the featured piece",
            "Harsh color shift altering fabric dye shade"
        ),
        auditCriteria = listOf(
            "Silhouette & Plumb",
            "Drape & Lighting",
            "Weave Sharpness",
            "True Fabric Color",
            "Background Focus"
        ),
        exportPresets = listOf(
            ExportCropPreset("store_grid", "Store Grid", "3:4", 3f, 4f),
            ExportCropPreset("lookbook", "Lookbook", "4:5", 4f, 5f),
            ExportCropPreset("square", "Catalog", "1:1", 1f, 1f),
            ExportCropPreset("story", "Drop", "9:16", 9f, 16f)
        ),
        colorTune = VerticalColorTune(
            warmthOffset = 0.01f,
            contrastMultiplier = 1.07f,
            saturationMultiplier = 1.04f,
            brightnessOffset = 4f
        ),
        aiSystemRole = "You are a high-fashion lookbook and apparel e-commerce photographer. Classify the shot (Full Lookbook, Garment Flatlay, Hanger Shot, Fabric Weave, or Footwear / Acc.). Check silhouette proportions, straight vertical plumb, true-to-life fabric dye color, harsh creases, exposed price tags, and competing racks in the background. Give ONE crisp physical move to elevate the shot for a boutique store page."
    )

    /**
     * General-purpose agent for casual shots of anything — streets, objects,
     * people, travel. Wide angle tolerance since any subject is valid.
     */
    val everydayBlueprint = VerticalBlueprint(
        id = ID_EVERYDAY,
        title = "Everyday & Casual",
        shortTitle = "Everyday",
        tagline = "Point, shoot, done — any subject, any scene.",
        audience = "Everyone — casual snapshots, streets, objects, people, and travel",
        category = VerticalCategory.LIFESTYLE,
        status = VerticalStatus.ACTIVE,
        opticalProfile = "1× wide • Auto exposure • Flash AUTO",
        defaultZoom = 1.0f,
        minRecommendedZoom = 0.8f,
        maxRecommendedZoom = 2.5f,
        defaultEvBias = 0.0f,
        flashPolicy = FlashPolicy.AUTO_BALANCED,
        overlayGuideType = OverlayGuideType.PRODUCT_STAGE,
        defaultAngleTarget = AngleTarget(
            name = "35° Natural Three-Quarter",
            targetPitchDeg = 35f,
            pitchToleranceDeg = 20f,
            rollToleranceDeg = 6f
        ),
        subArchetypes = listOf(
            SubArchetypeRule(
                id = "casual_snapshot",
                label = "Casual Snapshot",
                preferredAngle = "35° Natural",
                targetPitchDeg = 35f,
                recommendedZoom = 1.0f,
                evBias = 0.0f,
                proTip = "Hold at chest height and let the scene breathe — step back if anything feels cramped."
            ),
            SubArchetypeRule(
                id = "street_scene",
                label = "Street & Scene",
                preferredAngle = "15° Eye-Level",
                targetPitchDeg = 15f,
                recommendedZoom = 1.0f,
                evBias = -0.2f,
                proTip = "Keep the horizon level and use curbs, wires, or pathways as leading lines."
            ),
            SubArchetypeRule(
                id = "object_detail",
                label = "Object Detail",
                preferredAngle = "45° Close-Up",
                targetPitchDeg = 45f,
                recommendedZoom = 2.0f,
                evBias = -0.3f,
                proTip = "Fill the frame with the subject and use side light to reveal its texture."
            ),
            SubArchetypeRule(
                id = "people_group",
                label = "People & Groups",
                preferredAngle = "0° Eye-Level",
                targetPitchDeg = 0f,
                recommendedZoom = 1.0f,
                evBias = 0.0f,
                proTip = "Keep everyone at the same distance from the camera so faces stay equally sharp."
            ),
            SubArchetypeRule(
                id = "travel_scenic",
                label = "Travel & Scenic",
                preferredAngle = "10° Horizon Lock",
                targetPitchDeg = 10f,
                recommendedZoom = 1.0f,
                evBias = -0.3f,
                proTip = "Level the horizon and expose for the sky so highlights don't blow out."
            )
        ),
        clutterChecks = listOf(
            "Tilting horizon or crooked verticals",
            "Harsh overhead light and deep shadows under eyes",
            "Distracting background objects competing with the subject",
            "Phone shadow or reflection in the frame"
        ),
        auditCriteria = listOf(
            "Composition & Framing",
            "Lighting & Exposure",
            "Sharpness & Focus",
            "Natural Color Balance",
            "Background Cleanliness"
        ),
        exportPresets = listOf(
            ExportCropPreset("square", "Square", "1:1", 1f, 1f),
            ExportCropPreset("portrait", "Portrait", "4:5", 4f, 5f),
            ExportCropPreset("wide", "Wide", "16:9", 16f, 9f),
            ExportCropPreset("story", "Story", "9:16", 9f, 16f)
        ),
        colorTune = VerticalColorTune(
            warmthOffset = 0.01f,
            contrastMultiplier = 1.05f,
            saturationMultiplier = 1.05f,
            brightnessOffset = 3f
        ),
        aiSystemRole = "You are a versatile everyday photography guide directing a smartphone camera. Classify the scene (Casual Snapshot, Street & Scene, Object Detail, People & Groups, or Travel & Scenic). Watch for a level horizon, balanced exposure, sharp focus on the main subject, natural colors, and a clean background. Give ONE concise, friendly physical direction to improve any casual shot."
    )

    val activeVerticals: List<VerticalBlueprint> = listOf(
        foodBlueprint,
        portraitBlueprint,
        realEstateBlueprint,
        productBlueprint,
        apparelBlueprint,
        everydayBlueprint
    )

    val comingSoonVerticals: List<VerticalBlueprint> = listOf(
        comingSoon("automotive", "Automotive & Bikes", "Auto", "Reflections, low 3/4 stance, wheel alignment.", "Dealerships & resellers", VerticalCategory.BUSINESS),
        comingSoon("kids_family", "Kids & Family", "Family", "High-shutter candid burst, eye-level warmth.", "Parents & family studios", VerticalCategory.LIFESTYLE),
        comingSoon("events", "Events & Weddings", "Events", "Anti-blur low-light timing, stage exposure lock.", "Planners & hosts", VerticalCategory.EVENTS),
        comingSoon("street", "Street & Urban", "Street", "Leading lines, crisp silhouettes, fast capture.", "Urban creators & travelers", VerticalCategory.CREATIVE),
        comingSoon("scenic", "Scenic & Travel", "Scenic", "Horizon lock, golden-hour highlight balance.", "Travelers & tourism boards", VerticalCategory.CREATIVE),
        comingSoon("beauty_salon", "Beauty & Salon", "Beauty", "Ring-light balance, true hair & nail tone.", "Salons, stylists, MUAs", VerticalCategory.BUSINESS),
        comingSoon("fitness", "Fitness & Athletics", "Fitness", "High-contrast directional shaping, action burst.", "Trainers & gyms", VerticalCategory.LIFESTYLE),
        comingSoon("pets", "Pet Photography", "Pets", "Eye-height framing, ultra-fast fur sharpness.", "Pet owners & groomers", VerticalCategory.LIFESTYLE),
        comingSoon("storefronts", "Storefronts & Signage", "Stores", "Straight facade plumb, crisp legible signage.", "Local shops & cafes", VerticalCategory.BUSINESS),
        comingSoon("nightlife", "Nightlife & Concerts", "Night", "Zero blown neon, clean high-ISO exposure.", "Venues, DJs, musicians", VerticalCategory.EVENTS)
    )

    private fun comingSoon(
        id: String,
        title: String,
        shortTitle: String,
        tagline: String,
        audience: String,
        category: VerticalCategory
    ): VerticalBlueprint = VerticalBlueprint(
        id = id,
        title = title,
        shortTitle = shortTitle,
        tagline = tagline,
        audience = audience,
        category = category,
        status = VerticalStatus.COMING_SOON,
        opticalProfile = "Blueprint queued",
        defaultZoom = 1.0f,
        minRecommendedZoom = 1.0f,
        maxRecommendedZoom = 3.0f,
        defaultEvBias = 0f,
        flashPolicy = FlashPolicy.AUTO_BALANCED,
        overlayGuideType = OverlayGuideType.PRODUCT_STAGE,
        defaultAngleTarget = AngleTarget("Level", 0f, 5f, 4f),
        subArchetypes = emptyList(),
        clutterChecks = emptyList(),
        auditCriteria = emptyList(),
        exportPresets = emptyList(),
        colorTune = VerticalColorTune(0f, 1.0f, 1.0f, 0f),
        aiSystemRole = ""
    )

    val missionPacks: List<ShotMissionPack> = listOf(
        ShotMissionPack(
            id = "mission_everyday",
            verticalId = ID_EVERYDAY,
            title = "Everyday Snap Pack",
            subtitle = "Casual snapshot, street scene & detail close-up",
            steps = listOf(
                ShotMissionStep("casual_snapshot", "Casual Snapshot", "Chest height, let the scene breathe"),
                ShotMissionStep("street_scene", "Street & Scene", "Level horizon, use leading lines"),
                ShotMissionStep("object_detail", "Object Detail", "Fill the frame, use side light")
            )
        ),
        ShotMissionPack(
            id = "mission_food",
            verticalId = ID_FOOD,
            title = "Menu Launch Pack",
            subtitle = "Hero dish, overhead spread & texture close-up",
            steps = listOf(
                ShotMissionStep("tall_hero", "Stacked Hero", "Drop low to show height & garnish"),
                ShotMissionStep("flatlay", "Flatlay Spread", "Hold overhead parallel to the table"),
                ShotMissionStep("textured", "Detail Bite", "Use side light for crust & gloss")
            )
        ),
        ShotMissionPack(
            id = "mission_portrait",
            verticalId = ID_PORTRAIT,
            title = "Creator Profile Pack",
            subtitle = "Headshot, editorial mood & full-body stance",
            steps = listOf(
                ShotMissionStep("headshot", "Clean Headshot", "Eye-level at 2.5× facing soft light"),
                ShotMissionStep("editorial", "Editorial Angle", "45° to window for gentle depth"),
                ShotMissionStep("full_body", "Full-Body", "Lower to waist height for tall lines")
            )
        ),
        ShotMissionPack(
            id = "mission_real_estate",
            verticalId = ID_REAL_ESTATE,
            title = "Airbnb Room Pack",
            subtitle = "Wide hero, kitchen/bath & signature vignette",
            steps = listOf(
                ShotMissionStep("wide_hero", "Room Hero", "Lock 0° plumb from the doorway"),
                ShotMissionStep("kitchen_bath", "Kitchen / Bath", "Clear counters & shoot straight"),
                ShotMissionStep("vignette", "Lifestyle Corner", "Frame one chair, lamp, or detail")
            )
        ),
        ShotMissionPack(
            id = "mission_product",
            verticalId = ID_PRODUCT,
            title = "Marketplace Pack",
            subtitle = "3/4 hero, straight packaging & macro detail",
            steps = listOf(
                ShotMissionStep("hero_34", "3/4 Hero Shot", "Turn product 30° for front + depth"),
                ShotMissionStep("packaging", "Box Straight-On", "0° dead-center for parallel edges"),
                ShotMissionStep("macro", "Macro Detail", "Brace elbows for crisp texture")
            )
        ),
        ShotMissionPack(
            id = "mission_apparel",
            verticalId = ID_APPAREL,
            title = "Lookbook Drop Pack",
            subtitle = "Full silhouette, hanger drape & fabric weave",
            steps = listOf(
                ShotMissionStep("lookbook", "Full Lookbook", "Hold at hip level, strictly plumb"),
                ShotMissionStep("hanger", "Hanger Shot", "Neutral wall with diagonal window light"),
                ShotMissionStep("fabric", "Fabric Weave", "Raking side light on knit/stitching")
            )
        )
    )

    fun missionFor(verticalId: String): ShotMissionPack? =
        missionPacks.firstOrNull { it.verticalId == verticalId }

    fun findActive(id: String): VerticalBlueprint =
        activeVerticals.firstOrNull { it.id == id } ?: foodBlueprint
}

