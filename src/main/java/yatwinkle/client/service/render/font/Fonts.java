package yatwinkle.client.service.render.font;

import yatwinkle.client.service.render.msdf.MsdfFont;

public final class Fonts {
    public static final Font REGULAR;
//    public static final Font MEDIUM;
//    public static final Font SEMIBOLD;
//    public static final Font BOLD;
//    public static final Font ICONS;

    static {
        REGULAR = new Font(MsdfFont.builder()
                .atlas("biko")
                .data("biko")
                .build());

//        MEDIUM = new Font(MsdfFont.builder()
//                .atlas("sf_pro_medium")
//                .data("sf_pro_medium")
//                .build());
//
//        SEMIBOLD = new Font(MsdfFont.builder()
//                .atlas("sf_pro_semibold")
//                .data("sf_pro_semibold")
//                .build());
//
//        BOLD = new Font(MsdfFont.builder()
//                .atlas("sf_pro_bold")
//                .data("sf_pro_bold")
//                .build());
//
//        ICONS = new Font(MsdfFont.builder()
//                .atlas("void_icons")
//                .data("void_icons")
//                .build());
    }

    private Fonts() {}
}
