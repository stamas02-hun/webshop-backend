INSERT INTO PICTURES VALUES
                         ( '25', '/app/uploads/defaults/products/case.png', '/app/uploads/defaults/products/case-sm.png', '/app/uploads/defaults/products/case-md.png'),
                         ( '26', '/app/uploads/defaults/products/cpu.png', '/app/uploads/defaults/products/cpu-sm.png', '/app/uploads/defaults/products/cpu-md.png'),
                         ( '27', '/app/uploads/defaults/products/gpu.png', '/app/uploads/defaults/products/gpu-sm.png', '/app/uploads/defaults/products/gpu-md.png'),
                         ( '28', '/app/uploads/defaults/products/mb.png', '/app/uploads/defaults/products/mb-sm.png', '/app/uploads/defaults/products/mb-md.png'),
                         ( '29', '/app/uploads/defaults/products/ram.png', '/app/uploads/defaults/products/ram-sm.png', '/app/uploads/defaults/products/ram-md.png'),
                         ( '30', '/app/uploads/defaults/products/ac.png', '/app/uploads/defaults/products/ac-sm.png', '/app/uploads/defaults/products/ac-md.png'),
                         ( '31', '/app/uploads/defaults/products/aio.png', '/app/uploads/defaults/products/aio-sm.png', '/app/uploads/defaults/products/aio-md.png');

BEGIN;

WITH product_data (
    id,
    category_id,
    brand_id,
    name,
    description,
    price,
    stock,
    featured,
    listed
) AS (
    VALUES
        (8,   1, 1, 'AetherForge X1 Motherboard',       'A reliable motherboard designed for balanced desktop systems.', 149.99, 500, false, true),
        (9,   2, 1, 'QuantumCore C4 Processor',         'A responsive processor suitable for gaming and daily workloads.', 229.50, 500, false, true),
        (10,  3, 1, 'GlacierLoop 240 Water Cooler',     'A compact liquid cooling solution with quiet operation.', 109.99, 500, false, true),
        (11,  4, 1, 'IronBreeze Tower Cooler',          'A durable air cooler with efficient heat dissipation.', 54.75, 500, false, true),
        (12,  8, 1, 'NovaPulse 16GB Memory Kit',        'Fast system memory designed for stable multitasking.', 72.99, 500, false, true),
        (13,  9, 1, 'NebulaRender G6 Graphics Card',    'A capable graphics card for smooth high-resolution visuals.', 479.99, 500, false, true),
        (14, 10, 1, 'ObsidianVault Mid Tower Case',     'A spacious computer case with practical cable management.', 94.50, 500, false, true),

        (15,  1, 1, 'TitanCircuit Pro Motherboard',     'A versatile motherboard with dependable expansion options.', 189.99, 500, false, true),
        (16,  2, 1, 'HelixCore H6 Processor',           'A six-core processor built for responsive everyday computing.', 264.99, 500, false, true),
        (17,  3, 1, 'ArcticStream 360 Water Cooler',    'A high-capacity liquid cooler for demanding processors.', 139.95, 500, false, true),
        (18,  4, 1, 'FrostWing Compact Cooler',         'A compact air cooler suitable for smaller computer builds.', 39.99, 500, false, true),
        (19,  8, 1, 'PhotonRush 32GB Memory Kit',       'High-capacity memory for content creation and gaming.', 124.50, 500, false, true),
        (20,  9, 1, 'VortexVision GX Graphics Card',    'A modern graphics card offering detailed and fluid rendering.', 539.00, 500, false, true),
        (21, 10, 1, 'CrystalFrame Airflow Case',        'An airflow-focused case with a clear side panel.', 109.99, 500, false, true),

        (22,  1, 1, 'SolarGrid M5 Motherboard',         'A stable motherboard platform for performance-focused systems.', 174.25, 500, false, true),
        (23,  2, 1, 'VertexCore V8 Processor',          'An eight-core processor for multitasking and entertainment.', 319.99, 500, false, true),
        (24,  3, 1, 'HydroNova 280 Water Cooler',       'A quiet liquid cooler with a large dual-fan radiator.', 124.99, 500, false, true),
        (25,  4, 1, 'CopperPeak Dual Fan Cooler',       'A dual-fan air cooler providing strong thermal performance.', 68.50, 500, false, true),
        (26,  8, 1, 'EchoByte 16GB Memory Kit',         'Dependable memory modules with consistent operating speeds.', 67.80, 500, false, true),
        (27,  9, 1, 'PhantomPixel X7 Graphics Card',    'A graphics accelerator designed for modern gaming systems.', 629.99, 500, false, true),
        (28, 10, 1, 'SteelHaven Full Tower Case',       'A large case offering extensive storage and cooling support.', 159.00, 500, false, true),

        (29,  1, 1, 'LunarLink Elite Motherboard',      'A feature-rich motherboard with flexible connectivity.', 214.99, 500, false, true),
        (30,  2, 1, 'PulseEngine P5 Processor',         'An efficient processor with reliable boost performance.', 199.99, 500, false, true),
        (31,  3, 1, 'PolarFlow 240 Water Cooler',       'A streamlined liquid cooler for quiet desktop operation.', 99.50, 500, false, true),
        (32,  4, 1, 'StormFin Performance Cooler',      'A fin-stack air cooler built for sustained processor loads.', 59.90, 500, false, true),
        (33,  8, 1, 'HyperNova 64GB Memory Kit',        'Large-capacity memory intended for demanding applications.', 229.99, 500, false, true),
        (34,  9, 1, 'AuroraFrame G8 Graphics Card',     'A powerful graphics card with advanced visual processing.', 749.99, 500, false, true),
        (35, 10, 1, 'ShadowMesh Compact Case',          'A compact mesh case with efficient internal airflow.', 79.95, 500, false, true),

        (36,  1, 1, 'VectorForge Z7 Motherboard',       'A performance motherboard with a reinforced expansion layout.', 239.00, 500, false, true),
        (37,  2, 1, 'IonCore I7 Processor',             'A responsive multi-core processor for mixed workloads.', 289.50, 500, false, true),
        (38,  3, 1, 'BlueTide 360 Water Cooler',        'A triple-fan water cooler for high-output processors.', 154.99, 500, false, true),
        (39,  4, 1, 'SilentCrag Air Cooler',            'A low-noise air cooler with a dense aluminium heatsink.', 49.99, 500, false, true),
        (40,  8, 1, 'VoltStream 32GB Memory Kit',       'Responsive system memory for productivity and gaming.', 119.90, 500, false, true),
        (41,  9, 1, 'TitanShade XT Graphics Card',      'A high-performance graphics card for detailed virtual worlds.', 819.99, 500, false, true),
        (42, 10, 1, 'NovaChamber Gaming Case',          'A modern gaming case with generous cooling clearance.', 129.99, 500, false, true),

        (43,  1, 1, 'ZenithBoard A6 Motherboard',       'A practical motherboard supporting versatile desktop builds.', 159.49, 500, false, true),
        (44,  2, 1, 'MeteorCore M9 Processor',          'A high-throughput processor designed for intensive computing.', 389.99, 500, false, true),
        (45,  3, 1, 'CryoRing 280 Water Cooler',        'A dual-fan liquid cooler providing stable thermal control.', 132.00, 500, false, true),
        (46,  4, 1, 'GraniteWind CPU Cooler',           'A sturdy air cooler with straightforward installation.', 44.75, 500, false, true),
        (47,  8, 1, 'PrismByte 16GB Memory Kit',        'Compact memory modules with stable operating performance.', 74.50, 500, false, true),
        (48,  9, 1, 'SolarFlare G5 Graphics Card',      'A balanced graphics card for creative and gaming workloads.', 459.00, 500, false, true),
        (49, 10, 1, 'IronShell Silent Case',            'A sound-dampened case designed for quiet computer systems.', 119.99, 500, false, true),

        (50,  1, 1, 'OrbitLink B4 Motherboard',         'A compact motherboard with essential modern connectivity.', 134.99, 500, false, true),
        (51,  2, 1, 'FusionCore F6 Processor',          'A balanced processor offering efficient multi-core operation.', 244.99, 500, false, true),
        (52,  3, 1, 'FrostCircuit 240 Water Cooler',    'A dependable liquid cooler for mainstream desktop processors.', 104.25, 500, false, true),
        (53,  4, 1, 'AeroSpire RGB Cooler',             'An illuminated air cooler with strong everyday cooling.', 57.99, 500, false, true),
        (54,  8, 1, 'ThunderRAM 32GB Memory Kit',       'Fast memory designed for responsive application switching.', 129.99, 500, false, true),
        (55,  9, 1, 'NightRay Z9 Graphics Card',        'A premium graphics card for high-fidelity visual output.', 899.50, 500, false, true),
        (56, 10, 1, 'AeroVault Mesh Case',              'A mesh-front case offering unrestricted component ventilation.', 99.99, 500, false, true),

        (57,  1, 1, 'CipherBoard X3 Motherboard',       'A dependable motherboard with a clean and flexible layout.', 169.00, 500, false, true),
        (58,  2, 1, 'NovaThread N8 Processor',          'An eight-core processor optimized for concurrent applications.', 334.50, 500, false, true),
        (59,  3, 1, 'LiquidArc 360 Water Cooler',       'A large liquid cooler designed for sustained thermal loads.', 164.99, 500, false, true),
        (60,  4, 1, 'BorealTower CPU Cooler',           'A tower-style cooler with quiet high-volume airflow.', 62.50, 500, false, true),
        (61,  8, 1, 'CrystalClock 64GB Memory Kit',     'High-capacity memory for professional and enthusiast systems.', 239.00, 500, false, true),
        (62,  9, 1, 'Hyperion G7 Graphics Card',        'A high-speed graphics card for immersive digital experiences.', 699.99, 500, false, true),
        (63, 10, 1, 'VertexBox Mini Tower Case',        'A compact tower case with a space-efficient internal design.', 69.99, 500, false, true),

        (64,  1, 1, 'EmberGrid R5 Motherboard',         'A robust motherboard designed for reliable system operation.', 184.50, 500, false, true),
        (65,  2, 1, 'ApexCore A10 Processor',           'A ten-core processor for heavy multitasking workloads.', 429.99, 500, false, true),
        (66,  3, 1, 'OceanPulse 280 Water Cooler',      'A quiet liquid cooling system with balanced fan control.', 127.99, 500, false, true),
        (67,  4, 1, 'IceHammer Dual Tower Cooler',      'A dual-tower heatsink for high-performance processor cooling.', 79.90, 500, false, true),
        (68,  8, 1, 'VectorRAM 16GB Memory Kit',        'Efficient memory modules for reliable desktop performance.', 69.99, 500, false, true),
        (69,  9, 1, 'EclipseRender X6 Graphics Card',   'A versatile graphics card for gaming and media production.', 569.95, 500, false, true),
        (70, 10, 1, 'TitanFrame Workstation Case',      'A durable case with extensive workstation component support.', 174.99, 500, false, true),

        (71,  1, 1, 'RadiantCircuit S8 Motherboard',    'An advanced motherboard with ample storage connectivity.', 224.99, 500, false, true),
        (72,  2, 1, 'VelocityCore V12 Processor',       'A twelve-core processor suited to demanding parallel tasks.', 489.00, 500, false, true),
        (73,  3, 1, 'GlacialWave 240 Water Cooler',     'A quiet liquid cooler with a compact radiator assembly.', 114.99, 500, false, true),
        (74,  4, 1, 'CloudFin Low Profile Cooler',      'A low-profile cooler for compact desktop configurations.', 36.99, 500, false, true),
        (75,  8, 1, 'StellarByte 32GB Memory Kit',      'High-speed memory offering consistent multitasking performance.', 134.75, 500, false, true),
        (76,  9, 1, 'CometStrike G9 Graphics Card',     'A powerful graphics processor for demanding visual workloads.', 949.99, 500, false, true),
        (77, 10, 1, 'LunarForge Showcase Case',         'A display-oriented case with broad component visibility.', 144.50, 500, false, true),

        (78,  1, 1, 'PhantomLink D5 Motherboard',       'A modern motherboard offering flexible hardware compatibility.', 179.99, 500, false, true),
        (79,  2, 1, 'ChronoCore C8 Processor',          'A multi-core processor with responsive boost behavior.', 349.99, 500, false, true),
        (80,  3, 1, 'HydraChill 360 Water Cooler',      'A high-performance liquid cooler with three radiator fans.', 169.50, 500, false, true),
        (81,  4, 1, 'TerraBreeze CPU Cooler',           'A reliable air cooler for balanced thermal management.', 46.99, 500, false, true),
        (82,  8, 1, 'IonPulse 64GB Memory Kit',         'Large memory capacity for complex and data-heavy applications.', 249.99, 500, false, true),
        (83,  9, 1, 'ZenithPixel Z8 Graphics Card',     'A premium graphics card offering smooth high-detail rendering.', 839.00, 500, false, true),
        (84, 10, 1, 'StormVault Airflow Case',          'A ventilated case designed for high-airflow component layouts.', 114.99, 500, false, true),

        (85,  1, 1, 'AuroraBoard Q7 Motherboard',       'A well-equipped motherboard for modern desktop components.', 199.99, 500, false, true),
        (86,  2, 1, 'TitanThread T6 Processor',         'A capable processor for gaming, streaming, and productivity.', 279.95, 500, false, true),
        (87,  3, 1, 'CrystalFlow 280 Water Cooler',     'A dual-fan water cooler with quiet pump operation.', 136.99, 500, false, true),
        (88,  4, 1, 'BlizzardPeak Air Cooler',          'A high-capacity air cooler with a large cooling surface.', 73.50, 500, false, true),
        (89,  8, 1, 'AetherRAM 16GB Memory Kit',        'Stable memory modules for everyday desktop applications.', 64.99, 500, false, true),
        (90,  9, 1, 'VoltVision G4 Graphics Card',      'An efficient graphics card for mainstream gaming systems.', 399.99, 500, false, true),
        (91, 10, 1, 'PrismTower RGB Case',              'An illuminated tower case with customizable component space.', 124.00, 500, false, true),

        (92,  1, 1, 'SpectraGrid M9 Motherboard',       'A premium motherboard with extensive expansion capabilities.', 259.99, 500, false, true),
        (93,  2, 1, 'OrbitCore O9 Processor',           'A nine-core processor designed for sustained mixed workloads.', 374.50, 500, false, true),
        (94,  3, 1, 'ZeroFrost 240 Water Cooler',       'A compact liquid cooler for stable processor temperatures.', 101.99, 500, false, true),
        (95,  4, 1, 'IronCloud Silent Cooler',          'A quiet air cooler for low-noise desktop environments.', 52.99, 500, false, true),
        (96,  8, 1, 'NovaClock 32GB Memory Kit',        'Responsive memory with sufficient capacity for modern software.', 127.50, 500, false, true),
        (97,  9, 1, 'AstralRender X10 Graphics Card',   'An enthusiast graphics card for high-resolution rendering.', 1099.99, 500, false, true),
        (98, 10, 1, 'ShadowFrame Stealth Case',         'A minimalist case with concealed cable-routing channels.', 104.99, 500, false, true),

        (99,  1, 1, 'CoreMatrix B8 Motherboard',        'A dependable motherboard for balanced performance systems.', 194.99, 500, false, true),
        (100, 2, 1, 'PhotonCore P12 Processor',         'A twelve-core processor for intensive creative applications.', 519.99, 500, false, true),
        (101, 3, 1, 'ArcticHalo 360 Water Cooler',      'A triple-fan liquid cooler for enthusiast processor builds.', 179.99, 500, false, true),
        (102, 4, 1, 'TitanWind Pro Air Cooler',         'A performance air cooler with dual high-airflow fans.', 84.99, 500, false, true),
        (103, 8, 1, 'PulseRAM 64GB Memory Kit',         'High-capacity memory designed for demanding professional use.', 259.50, 500, false, true),
        (104, 9, 1, 'QuantumShade G11 Graphics Card',   'A flagship graphics card for advanced visual computing.', 1199.99, 500, false, true),
        (105,10, 1, 'NebulaCase Panorama Tower',        'A panoramic case with wide internal component visibility.', 154.99, 500, false, true),

        (106, 1, 1, 'VertexMatrix X9 Motherboard',      'A high-end motherboard for powerful custom desktop systems.', 284.99, 500, false, true),
        (107, 2, 1, 'SolarCore S16 Processor',          'A sixteen-core processor for heavy parallel processing tasks.', 649.99, 500, false, true)
)
INSERT INTO products (
    id,
    category_id,
    brand_id,
    name,
    description,
    price,
    stock,
    featured,
    listed
)
SELECT
    id,
    category_id,
    brand_id,
    name,
    description,
    price,
    stock,
    featured,
    listed
FROM product_data;


-- Create one products_pictures record for every inserted product.
INSERT INTO products_pictures (
    product_id,
    picture_id
)
SELECT
    id AS product_id,
    CASE category_id
        WHEN 1  THEN 28
        WHEN 2  THEN 26
        WHEN 3  THEN 31
        WHEN 4  THEN 30
        WHEN 8  THEN 29
        WHEN 9  THEN 27
        WHEN 10 THEN 25
    END AS picture_id
FROM products
WHERE id BETWEEN 8 AND 107;


-- Synchronize the sequence with the greatest existing product ID.
-- With IDs ending at 107, the next nextval() result will be 108.
SELECT setval(
    'products_id_seq',
    COALESCE((SELECT MAX(id) FROM products), 1),
    true
);

COMMIT;
