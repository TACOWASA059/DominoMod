package com.github.tacowasa059.dominomod;

/**
 * The list of all domino block ids (one per CSS color name).
 * Each id is registered as a block + block item. The texture name is the id with the
 * trailing "_domino" stripped (e.g. "aliceblue_domino" -> texture "dominomod:block/aliceblue").
 * This file is generated from the 1.16.5 DominoList enum.
 */
public final class DominoColors {

    private DominoColors() {
    }

    public static final String[] IDS = {
            "aliceblue_domino", "antiquewhite_domino", "aqua_domino", "aquamarine_domino", "azure_domino", "beige_domino",
            "bisque_domino", "black_domino", "blanchedalmond_domino", "blue_domino", "blueviolet_domino", "brown_domino",
            "burlywood_domino", "cadetblue_domino", "chartreuse_domino", "chocolate_domino", "coral_domino", "cornflowerblue_domino",
            "cornsilk_domino", "crimson_domino", "cyan_domino", "darkblue_domino", "darkcyan_domino", "darkgoldenrod_domino",
            "darkgray_domino", "darkgreen_domino", "darkgrey_domino", "darkkhaki_domino", "darkmagenta_domino", "darkolivegreen_domino",
            "darkorange_domino", "darkorchid_domino", "darkred_domino", "darksalmon_domino", "darkseagreen_domino", "darkslateblue_domino",
            "darkslategray_domino", "darkslategrey_domino", "darkturquoise_domino", "darkviolet_domino", "deeppink_domino", "deepskyblue_domino",
            "dimgray_domino", "dimgrey_domino", "dodgerblue_domino", "firebrick_domino", "floralwhite_domino", "forestgreen_domino",
            "fuchsia_domino", "gainsboro_domino", "ghostwhite_domino", "gold_domino", "goldenrod_domino", "gray_domino",
            "green_domino", "greenyellow_domino", "grey_domino", "honeydew_domino", "hotpink_domino", "indianred_domino",
            "indigo_domino", "ivory_domino", "khaki_domino", "lavender_domino", "lavenderblush_domino", "lawngreen_domino",
            "lemonchiffon_domino", "lightblue_domino", "lightcoral_domino", "lightcyan_domino", "lightgoldenrodyellow_domino", "lightgray_domino",
            "lightgreen_domino", "lightgrey_domino", "lightpink_domino", "lightsalmon_domino", "lightseagreen_domino", "lightskyblue_domino",
            "lightslategray_domino", "lightslategrey_domino", "lightsteelblue_domino", "lightyellow_domino", "lime_domino", "limegreen_domino",
            "linen_domino", "magenta_domino", "maroon_domino", "mediumaquamarine_domino", "mediumblue_domino", "mediumorchid_domino",
            "mediumpurple_domino", "mediumseagreen_domino", "mediumslateblue_domino", "mediumspringgreen_domino", "mediumturquoise_domino", "mediumvioletred_domino",
            "midnightblue_domino", "mintcream_domino", "mistyrose_domino", "moccasin_domino", "navajowhite_domino", "navy_domino",
            "oldlace_domino", "olive_domino", "olivedrab_domino", "orange_domino", "orangered_domino", "orchid_domino",
            "palegoldenrod_domino", "palegreen_domino", "paleturquoise_domino", "palevioletred_domino", "papayawhip_domino", "peachpuff_domino",
            "peru_domino", "pink_domino", "plum_domino", "powderblue_domino", "purple_domino", "rebeccapurple_domino",
            "red_domino", "rosybrown_domino", "royalblue_domino", "saddlebrown_domino", "salmon_domino", "sandybrown_domino",
            "seagreen_domino", "seashell_domino", "sienna_domino", "silver_domino", "skyblue_domino", "slateblue_domino",
            "slategray_domino", "slategrey_domino", "snow_domino", "springgreen_domino", "steelblue_domino", "tan_domino",
            "teal_domino", "thistle_domino", "tomato_domino", "turquoise_domino", "violet_domino", "wheat_domino",
            "white_domino", "whitesmoke_domino", "yellow_domino", "yellowgreen_domino",
    };

    /** Returns the texture base name for a domino id (strips the trailing "_domino"). */
    public static String textureOf(String id) {
        return id.endsWith("_domino") ? id.substring(0, id.length() - "_domino".length()) : id;
    }
}
