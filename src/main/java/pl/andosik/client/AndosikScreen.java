package pl.andosik.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Original Andosik module browser. The layout takes inspiration from modern
 * Minecraft client launchers, while all artwork and implementation are original.
 */
public class AndosikScreen extends Screen {
    private static final int BG = 0xF20B0D10;
    private static final int PANEL = 0xF20B0D10;
    private static final int CARD = 0xFF101316;
    private static final int CARD_HOVER = 0xFF303943;
    private static final int LINE = 0xFF20252B;
    private static final int RED = 0xFFE6333A;
    private static final int RED_DARK = 0xFF642126;
    private static final int WHITE = 0xFFF2F2F2;
    private static final int MUTED = 0xFF92969C;
    private static final int GREEN = 0xFF36B94A;

    private record Module(String id, String name, String description, String category, String shortcut, boolean ready) {}
    private static final Module[] MODULES = {
        new Module("fps","FPS Counter","Pokazuje aktualną liczbę klatek na sekundę.","HUD","",true),
        new Module("cps","CPS Counter","Zlicza kliknięcia lewym przyciskiem myszy.","HUD","",true),
        new Module("coordinates","Coordinates","Wyświetla pozycję X, Y i Z gracza.","HUD","",true),
        new Module("ping","Ping","Pokazuje opóźnienie połączenia z serwerem.","HUD","",true),
        new Module("clock","Clock","Zegar z formatem 12 lub 24 godziny.","HUD","",true),
        new Module("keystrokes","Keystrokes","Wizualizacja WASD i klawisza skoku.","HUD","",true),
        new Module("armor","Armor Status","Pokazuje założone elementy zbroi i ich wytrzymałość.","HUD","",true),
        new Module("direction","Direction","Pokazuje kierunek patrzenia gracza.","HUD","",true),
        new Module("speed","Speedometer","Pokazuje aktualną prędkość poruszania się.","HUD","",true),
        new Module("durability","Durability","Wyświetla wytrzymałość trzymanego przedmiotu.","HUD","",true),
        new Module("itemcount","Item Counter","Pokazuje liczbę przedmiotów w ręce.","HUD","",true),
        new Module("crosshair","Custom Crosshair","Prosty, własny celownik ekranowy.","HUD","",true),
        new Module("brand","Andosik Brand","Napis Andosik Client na ekranie.","HUD","",true),
        new Module("zoom","Zoom","Przybliżenie obrazu podczas przytrzymania klawisza.","RUCH","C",true),
        new Module("togglesprint","Toggle Sprint","Przełączany sprint bez trzymania klawisza.","RUCH","G",true),
        new Module("perspective","Perspective","Szybkie przełączanie perspektywy kamery.","RUCH","",false),
        new Module("freelook","Freelook","Swobodne obracanie kamerą bez zmiany kierunku ruchu.","RUCH","",false),
        new Module("motionblur","Motion Blur","Efekt rozmycia ruchu kamery.","WYGLĄD","",false),
        new Module("fullbright","Fullbright","Rozjaśnienie ciemnych miejsc.","WYGLĄD","",false),
        new Module("timechanger","Time Changer","Lokalna zmiana pory dnia.","WYGLĄD","",false),
        new Module("clearwater","Clear Water","Lepsza widoczność pod wodą.","WYGLĄD","",false),
        new Module("waypoints","Waypoints","Zapisywanie i oznaczanie punktów na mapie.","NARZĘDZIA","",false),
        new Module("itemphysics","Item Physics","Zmiana wyglądu leżących przedmiotów.","WYGLĄD","",false),
        new Module("status","Status Effects","Czytelny panel aktywnych efektów mikstur.","HUD","",false),
        new Module("biome","Biome","Wyświetla nazwę aktualnego biomu.","HUD","",false),
        new Module("tab","Custom TAB","Konfiguracja wyglądu listy graczy.","HUD","",false),
        new Module("scoreboard","Scoreboard","Dodatkowe ustawienia tablicy wyników.","HUD","",false),
        new Module("chat","Chat","Ustawienia wyglądu i przezroczystości czatu.","NARZĘDZIA","",false),
        new Module("profiles","Profiles","Zapisywanie i wczytywanie konfiguracji klienta.","NARZĘDZIA","",false),
        new Module("modmanager","Mod Manager","Zarządzanie dodatkowymi modami Fabric.","NARZĘDZIA","",false),
        new Module("voice","Voice Chat","Komunikacja głosowa wymagająca usługi serwerowej.","SPOŁECZNOŚĆ","",false),
        new Module("friends","Friends","Lista znajomych i status online.","SPOŁECZNOŚĆ","",false)
    };
    private static final String[] NAV = {"START","HUD","RUCH","WYGLĄD","NARZĘDZIA","SPOŁECZNOŚĆ","USTAWIENIA"};
    private String page = "START";
    private String search = "";
    private String selectedId = "";
    private int panelX, panelY, panelW, panelH, sidebarW, contentX, contentY, contentW;
    private int scroll;
    private boolean searchFocused;

    public AndosikScreen() { super(Text.literal("Andosik Client")); }

    @Override
    public void render(DrawContext ctx,int mouseX,int mouseY,float delta){
        ctx.fill(0,0,width,height,0x99000000);\n        ctx.fill(width/2-360,0,width/2+360,height,0x18000000);
        panelW=Math.min(1120,width-32);panelH=Math.min(625,height-40);
        panelX=(width-panelW)/2;panelY=Math.max(42,(height-panelH)/2+35);
        sidebarW=0;contentX=panelX+20;contentY=panelY+21;contentW=panelW-40;
        int headerY=panelY-82,navY=panelY-65;
        drawLogo(ctx,panelX-139,headerY+5);
        ctx.drawText(textRenderer,"MOD MENU",panelX-105,headerY+23,WHITE,true);
        ctx.fill(panelX+60,headerY+14,panelX+247,headerY+48,CARD);
        ctx.drawText(textRenderer,"☾   2026/11/29   07:44 PM",panelX+73,headerY+26,WHITE,true);
        int profileX=panelX+panelW-190;
        ctx.fill(profileX,headerY+2,profileX+145,headerY+55,CARD);
        ctx.fill(profileX+10,headerY+11,profileX+43,headerY+44,0xFFB88A78);
        ctx.drawText(textRenderer,"ANDOSIK",profileX+52,headerY+22,WHITE,true);
        ctx.drawText(textRenderer,"CLIENT",profileX+52,headerY+35,MUTED,false);
        String[] topIcons={"☏","⚙","✥"};
        for(int i=0;i<3;i++){int x=profileX+154+i*55;ctx.fill(x,headerY+2,x+48,headerY+55,CARD);ctx.drawCenteredTextWithShadow(textRenderer,topIcons[i],x+24,headerY+20,WHITE);}
        int modW=153;ctx.fill(panelX,navY,panelX+modW,navY+55,RED);ctx.fill(panelX,navY,panelX+modW,navY+2,0xFFFF6469);
        ctx.drawCenteredTextWithShadow(textRenderer,"▦   MOD MENU",panelX+modW/2,navY+22,WHITE);
        String[] icons={"⌂","▤","♧","◈","▣","☏","◎"};
        for(int i=0;i<icons.length;i++){int x=panelX+modW+10+i*66;ctx.fill(x,navY,x+56,navY+55,CARD);ctx.drawCenteredTextWithShadow(textRenderer,icons[i],x+28,navY+21,WHITE);}
        ctx.fill(panelX+panelW-42,navY+7,panelX+panelW-2,navY+47,CARD);
        ctx.drawCenteredTextWithShadow(textRenderer,"×",panelX+panelW-22,navY+20,RED);
        ctx.fill(panelX,panelY,panelX+panelW,panelY+panelH,0xF2090B0E);\n        ctx.fill(panelX,panelY,panelX+panelW,panelY+1,0xFF343A40);
        int top=panelY+20,fx=contentX;
        String[] filters={"WSZYSTKO","HUD","RUCH","WYGLĄD","TOOLS"};int[] widths={104,70,78,100,86};
        for(int i=0;i<filters.length;i++){boolean active=(i==0&&page.equals("START"))||(i>0&&page.equals(filters[i]));
            ctx.fill(fx,top,fx+widths[i],top+35,active?RED:CARD);
            ctx.drawCenteredTextWithShadow(textRenderer,filters[i],fx+widths[i]/2,top+12,active?WHITE:MUTED);fx+=widths[i]+8;}
        int searchW=220,searchX=panelX+panelW-searchW-94;
        ctx.fill(searchX,top,searchX+searchW,top+35,CARD);
        ctx.drawText(textRenderer,search.isEmpty()?"Search":search,searchX+13,top+13,search.isEmpty()?MUTED:WHITE,false);
        ctx.fill(searchX+searchW+10,top,searchX+searchW+48,top+35,CARD);
        ctx.drawCenteredTextWithShadow(textRenderer,"♥",searchX+29,top+12,MUTED);
        ctx.fill(searchX+searchW+58,top,searchX+searchW+96,top+35,CARD);
        ctx.drawCenteredTextWithShadow(textRenderer,"▦",searchX+searchW+77,top+12,MUTED);
        if(!selectedId.isEmpty())drawDetails(ctx,mouseX,mouseY);
        else if(page.equals("USTAWIENIA"))drawSettings(ctx);
        else drawModuleGrid(ctx,mouseX,mouseY);
    }

    private String pageSubtitle() {
        return switch (page) {
            case "START" -> "Twoje centrum sterowania klientem Minecraft.";
            case "HUD" -> "Włączaj moduły ekranowe i dopasuj je do własnego stylu.";
            case "RUCH" -> "Funkcje ułatwiające poruszanie się i kontrolę kamery.";
            case "WYGLĄD" -> "Ustawienia wizualne i efekty renderowania.";
            case "NARZĘDZIA" -> "Dodatkowe narzędzia, konfiguracje i zarządzanie.";
            case "SPOŁECZNOŚĆ" -> "Funkcje sieciowe wymagające odpowiedniej infrastruktury.";
            default -> "Ustawienia działania Andosik Client.";
        };
    }

    private void drawLogo(DrawContext ctx, int x, int y) {
        // Original crowned A mark made from simple geometric strokes.
        ctx.fill(x + 2, y + 8, x + 7, y + 25, RED);
        ctx.fill(x + 8, y + 2, x + 13, y + 25, RED);
        ctx.fill(x + 14, y + 8, x + 19, y + 25, RED);
        ctx.fill(x + 5, y + 18, x + 16, y + 22, RED);
        ctx.fill(x + 2, y + 2, x + 5, y + 8, RED);
        ctx.fill(x + 9, y - 2, x + 12, y + 3, RED);
        ctx.fill(x + 16, y + 2, x + 19, y + 8, RED);
        ctx.fill(x + 2, y + 6, x + 19, y + 9, RED);
    }

    private void drawNav(DrawContext ctx, int index, int mx, int my) {
        int x = panelX + 12, y = panelY + 91 + index * 39;
        boolean active = page.equals(NAV[index]);
        boolean hover = inside(mx, my, x, y, sidebarW - 24, 32);
        if (active) ctx.fill(x, y, x + sidebarW - 24, y + 32, RED_DARK);
        else if (hover) ctx.fill(x, y, x + sidebarW - 24, y + 32, CARD_HOVER);
        if (active) ctx.fill(x, y + 5, x + 3, y + 27, RED);
        String glyph = switch (index) { case 0 -> "⌂"; case 1 -> "▦"; case 2 -> "↗"; case 3 -> "◈"; case 4 -> "⚙"; case 5 -> "◎"; default -> "☷"; };
        ctx.drawText(textRenderer, glyph, x + 12, y + 10, active ? RED : MUTED, false);
        ctx.drawText(textRenderer, NAV[index], x + 34, y + 11, active ? WHITE : MUTED, true);
    }

    private void drawDashboard(DrawContext ctx, int mx, int my) {
        int y = contentY + 20;
        int gap = 12;
        int w = (contentW - gap) / 2;
        drawStat(ctx, contentX, y, w, 72, "MODUŁY GOTOWE", readyCount() + " działających funkcji", "✓");
        drawStat(ctx, contentX + w + gap, y, w, 72, "KATEGORIE", "HUD • Ruch • Wygląd • Narzędzia", "▦");
        ctx.drawText(textRenderer, "SZYBKI DOSTĘP", contentX, y + 94, MUTED, true);
        drawQuick(ctx, contentX, y + 116, w, "HUD", "Moduły ekranowe i edytor HUD", mx, my);
        drawQuick(ctx, contentX + w + gap, y + 116, w, "RUCH", "Zoom i Toggle Sprint", mx, my);
        drawQuick(ctx, contentX, y + 184, w, "WYGLĄD", "Efekty wizualne klienta", mx, my);
        drawQuick(ctx, contentX + w + gap, y + 184, w, "NARZĘDZIA", "Profile i dodatkowe narzędzia", mx, my);
        ctx.drawText(textRenderer, "Wszystkie moduły znajdziesz w menu po lewej stronie.", contentX, y + 270, MUTED, false);
    }

    private void drawStat(DrawContext ctx, int x, int y, int w, int h, String title, String value, String icon) {
        ctx.fill(x, y, x + w, y + h, CARD);
        ctx.fill(x, y, x + w, y + 1, LINE);
        ctx.fill(x, y + h - 1, x + w, y + h, LINE);
        ctx.fill(x, y, x + 3, y + h, RED);
        ctx.drawText(textRenderer, icon, x + 14, y + 15, RED, true);
        ctx.drawText(textRenderer, title, x + 34, y + 13, MUTED, true);
        ctx.drawText(textRenderer, value, x + 14, y + 39, WHITE, true);
    }

    private void drawQuick(DrawContext ctx, int x, int y, int w, String title, String subtitle, int mx, int my) {
        boolean hover = inside(mx, my, x, y, w, 56);
        ctx.fill(x, y, x + w, y + 56, hover ? CARD_HOVER : CARD);
        ctx.drawText(textRenderer, title, x + 13, y + 12, WHITE, true);
        ctx.drawText(textRenderer, subtitle, x + 13, y + 31, MUTED, false);
        ctx.drawText(textRenderer, "›", x + w - 18, y + 20, RED, true);
    }

    private void drawModuleGrid(DrawContext ctx,int mx,int my){
        List<Module> shown=visibleModules();int columns=4,gap=12,cardW=(contentW-gap*3)/4,cardH=176,startY=contentY+52;
        int visibleRows=Math.max(1,(panelY+panelH-34-startY)/(cardH+10));
        int maxScroll=Math.max(0,(int)Math.ceil((double)shown.size()/columns)-visibleRows);scroll=Math.max(0,Math.min(scroll,maxScroll));
        for(int i=scroll*columns;i<shown.size()&&i<(scroll+visibleRows)*columns;i++){
            int local=i-scroll*columns,x=contentX+(local%columns)*(cardW+gap),y=startY+(local/columns)*(cardH+10);
            drawModuleCard(ctx,shown.get(i),x,y,cardW,cardH,mx,my);}
        if(shown.isEmpty())ctx.drawText(textRenderer,"No modules found.",contentX,startY+15,MUTED,false);
    }

    private List<Module> visibleModules() {
        List<Module> result = new ArrayList<>();
        for (Module m : MODULES) {
            if (!page.equals("START") && !m.category().equals(page)) continue;
            if (!search.isEmpty() && !(m.name().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))
                    || m.description().toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT)))) continue;
            result.add(m);
        }
        return result;
    }

    private void drawModuleCard(DrawContext ctx,Module m,int x,int y,int w,int h,int mx,int my){
        boolean hover=inside(mx,my,x,y,w,h),enabled=isEnabled(m.id());
        ctx.fill(x,y,x+w,y+h,hover?0xFF252C33:0xFF121519);
        ctx.fill(x,y,x+w,y+2,hover?RED:0xFF252B31);ctx.fill(x,y+h-2,x+w,y+h,0xFF252B31);
        ctx.fill(x,y,x+2,y+h,0xFF252B31);ctx.fill(x+w-2,y,x+w,y+h,0xFF252B31);
        ctx.drawText(textRenderer,m.name(),x+20,y+23,WHITE,true);
        ctx.fill(x+w-45,y+17,x+w-17,y+44,0xFF1B2024);
        ctx.drawCenteredTextWithShadow(textRenderer,"✦",x+w-31,y+25,0xFF7F858B);
        if(!m.ready()){ctx.fill(x+8,y+7,x+70,y+24,0xFF292D31);ctx.drawText(textRenderer,"PLAN",x+17,y+12,MUTED,true);}
        ItemStack icon=moduleIcon(m.id());
        ctx.getMatrices().push();ctx.getMatrices().translate(x+w/2.0,y+77.0,0);ctx.getMatrices().scale(2.6f,2.6f,1.0f);
        ctx.drawItem(icon,-8,-8);ctx.getMatrices().pop();
        ctx.drawText(textRenderer,trim(m.description(),w-28),x+14,y+112,MUTED,false);\n        int buttonY=y+h-43,gearX=x+14;
        ctx.fill(gearX,buttonY,gearX+34,buttonY+34,0xFF1B2024);
        ctx.drawCenteredTextWithShadow(textRenderer,"⚙",gearX+17,buttonY+12,0xFF8C9298);
        int bx=x+56,bw=w-70,state=!m.ready()?0xFF25282C:(enabled?0xFF16451C:0xFF202326);
        ctx.fill(bx,buttonY,bx+bw,buttonY+34,state);
        ctx.drawCenteredTextWithShadow(textRenderer,!m.ready()?"W PLANACH":(enabled?"ON":"OFF"),bx+bw/2,buttonY+12,!m.ready()?MUTED:(enabled?GREEN:MUTED));
    }

    private ItemStack moduleIcon(String id) {
        return switch (id) {
            case "fps" -> new ItemStack(Items.CLOCK);
            case "cps" -> new ItemStack(Items.STONE_BUTTON);
            case "coordinates" -> new ItemStack(Items.COMPASS);
            case "ping" -> new ItemStack(Items.ENDER_PEARL);
            case "clock" -> new ItemStack(Items.CLOCK);
            case "keystrokes" -> new ItemStack(Items.OAK_SIGN);
            case "armor" -> new ItemStack(Items.IRON_CHESTPLATE);
            case "direction" -> new ItemStack(Items.RECOVERY_COMPASS);
            case "speed" -> new ItemStack(Items.FEATHER);
            case "durability" -> new ItemStack(Items.ANVIL);
            case "itemcount" -> new ItemStack(Items.HOPPER);
            case "crosshair" -> new ItemStack(Items.TARGET);
            case "brand" -> new ItemStack(Items.NETHER_STAR);
            case "zoom" -> new ItemStack(Items.SPYGLASS);
            case "togglesprint" -> new ItemStack(Items.SUGAR);
            case "perspective" -> new ItemStack(Items.ENDER_EYE);
            case "freelook" -> new ItemStack(Items.SPYGLASS);
            case "motionblur" -> new ItemStack(Items.GLOW_INK_SAC);
            case "fullbright" -> new ItemStack(Items.GLOWSTONE);
            case "timechanger" -> new ItemStack(Items.CLOCK);
            case "clearwater" -> new ItemStack(Items.WATER_BUCKET);
            case "waypoints" -> new ItemStack(Items.FILLED_MAP);
            case "itemphysics" -> new ItemStack(Items.DIAMOND);
            case "status" -> new ItemStack(Items.POTION);
            case "biome" -> new ItemStack(Items.GRASS_BLOCK);
            case "tab" -> new ItemStack(Items.PLAYER_HEAD);
            case "scoreboard" -> new ItemStack(Items.WRITABLE_BOOK);
            case "chat" -> new ItemStack(Items.PAPER);
            case "profiles" -> new ItemStack(Items.BOOK);
            case "modmanager" -> new ItemStack(Items.CRAFTING_TABLE);
            case "voice" -> new ItemStack(Items.NOTE_BLOCK);
            case "friends" -> new ItemStack(Items.PLAYER_HEAD);
            default -> new ItemStack(Items.AMETHYST_SHARD);
        };
    }

    private void drawDetails(DrawContext ctx, int mx, int my) {
        Module m = find(selectedId);
        if (m == null) { selectedId = ""; return; }
        int x = contentX, y = contentY + 16, w = contentW;
        ctx.drawText(textRenderer, "‹  WRÓĆ DO MODUŁÓW", x, y, RED, true);
        ctx.fill(x, y + 29, x + w, y + 150, CARD);
        ctx.fill(x, y + 29, x + 3, y + 150, RED);
        ctx.drawText(textRenderer, m.name(), x + 16, y + 44, WHITE, true);
        ctx.drawText(textRenderer, m.description(), x + 16, y + 65, MUTED, false);
        if (!m.ready()) {
            ctx.drawText(textRenderer, "Ten moduł nie jest jeszcze zaimplementowany. Nie udajemy, że przełącznik już działa.", x + 16, y + 101, 0xFFB27A31, false);
            ctx.drawText(textRenderer, "STATUS: W PLANACH", x + 16, y + 125, MUTED, true);
            return;
        }
        if (!m.shortcut().isEmpty()) {
            ctx.drawText(textRenderer, "AKTYWACJA", x + 16, y + 99, MUTED, true);
            ctx.drawText(textRenderer, "Klawisz " + m.shortcut() + "  •  zmień w Opcje → Sterowanie", x + 16, y + 119, WHITE, false);
        } else {
            ctx.drawText(textRenderer, "MODUŁ", x + 16, y + 99, MUTED, true);
            ctx.drawText(textRenderer, isEnabled(m.id()) ? "WŁĄCZONY" : "WYŁĄCZONY", x + 16, y + 119, isEnabled(m.id()) ? GREEN : MUTED, true);
            int bx = x + w - 125, by = y + 104;
            ctx.fill(bx, by, bx + 105, by + 28, RED_DARK);
            ctx.drawCenteredTextWithShadow(textRenderer, isEnabled(m.id()) ? "WYŁĄCZ" : "WŁĄCZ", bx + 52, by + 10, WHITE);
        }
        ctx.drawText(textRenderer, "DODATKOWE OPCJE", x, y + 172, MUTED, true);
        String option = switch (m.id()) {
            case "fps" -> "Etykieta FPS: " + onOff(AndosikConfig.fpsLabel);
            case "cps" -> "Etykieta CPS: " + onOff(AndosikConfig.cpsLabel);
            case "coordinates" -> "Miejsca po przecinku: " + onOff(AndosikConfig.coordinateDecimals);
            case "ping" -> "Jednostka ms: " + onOff(AndosikConfig.pingUnit);
            case "clock" -> "Format 24-godzinny: " + onOff(AndosikConfig.clock24Hour);
            case "keystrokes" -> "Pokazuj skok: " + onOff(AndosikConfig.keystrokesJump);
            default -> "Ten moduł nie ma dodatkowych opcji.";
        };
        ctx.fill(x, y + 192, x + w, y + 230, CARD);
        ctx.drawText(textRenderer, option, x + 13, y + 207, WHITE, false);
        if (hasOption(m.id())) ctx.drawText(textRenderer, "KLIKNIJ, ABY ZMIENIĆ", x + w - 160, y + 207, RED, true);
    }

    private void drawSettings(DrawContext ctx) {
        int x = contentX, y = contentY + 20, w = contentW;
        drawStat(ctx, x, y, w, 70, "OTWIERANIE MENU", "Domyślnie P  •  zmień w Opcje → Sterowanie", "⌨");
        drawStat(ctx, x, y + 84, w, 70, "KONFIGURACJA", "Ustawienia HUD zapisują się automatycznie.", "✓");
        drawStat(ctx, x, y + 168, w, 70, "WERSJA", "Andosik Client 0.2.0-dev  •  Fabric 1.21.4", "A");
    }

    private int readyCount() { int n = 0; for (Module m : MODULES) if (m.ready()) n++; return n; }
    private Module find(String id) { for (Module m : MODULES) if (m.id().equals(id)) return m; return null; }
    private String trim(String s, int max) { while (textRenderer.getWidth(s) > max && s.length() > 4) s = s.substring(0, s.length() - 4) + "..."; return s; }
    private boolean inside(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx <= x + w && my >= y && my <= y + h; }
    private String onOff(boolean v) { return v ? "WŁĄCZONE" : "WYŁĄCZONE"; }
    private boolean hasOption(String id) { return List.of("fps","cps","coordinates","ping","clock","keystrokes").contains(id); }

    private boolean isEnabled(String id) {
        return switch (id) {
            case "fps" -> AndosikConfig.showFps; case "cps" -> AndosikConfig.showCps;
            case "coordinates" -> AndosikConfig.showCoordinates; case "ping" -> AndosikConfig.showPing;
            case "clock" -> AndosikConfig.showClock; case "keystrokes" -> AndosikConfig.showKeystrokes;
            case "armor" -> AndosikConfig.showArmor; case "direction" -> AndosikConfig.showDirection;
            case "speed" -> AndosikConfig.showSpeed; case "durability" -> AndosikConfig.showDurability;
            case "itemcount" -> AndosikConfig.showItemCount; case "crosshair" -> AndosikConfig.showCrosshair;
            default -> true;
        };
    }

    private void toggle(String id) {
        switch (id) {
            case "fps" -> AndosikConfig.showFps = !AndosikConfig.showFps;
            case "cps" -> AndosikConfig.showCps = !AndosikConfig.showCps;
            case "coordinates" -> AndosikConfig.showCoordinates = !AndosikConfig.showCoordinates;
            case "ping" -> AndosikConfig.showPing = !AndosikConfig.showPing;
            case "clock" -> AndosikConfig.showClock = !AndosikConfig.showClock;
            case "keystrokes" -> AndosikConfig.showKeystrokes = !AndosikConfig.showKeystrokes;
            case "armor" -> AndosikConfig.showArmor = !AndosikConfig.showArmor;
            case "direction" -> AndosikConfig.showDirection = !AndosikConfig.showDirection;
            case "speed" -> AndosikConfig.showSpeed = !AndosikConfig.showSpeed;
            case "durability" -> AndosikConfig.showDurability = !AndosikConfig.showDurability;
            case "itemcount" -> AndosikConfig.showItemCount = !AndosikConfig.showItemCount;
            case "crosshair" -> AndosikConfig.showCrosshair = !AndosikConfig.showCrosshair;
        }
        AndosikConfig.save();
    }

    private void toggleOption(String id) {
        switch (id) {
            case "fps" -> AndosikConfig.fpsLabel = !AndosikConfig.fpsLabel;
            case "cps" -> AndosikConfig.cpsLabel = !AndosikConfig.cpsLabel;
            case "coordinates" -> AndosikConfig.coordinateDecimals = !AndosikConfig.coordinateDecimals;
            case "ping" -> AndosikConfig.pingUnit = !AndosikConfig.pingUnit;
            case "clock" -> AndosikConfig.clock24Hour = !AndosikConfig.clock24Hour;
            case "keystrokes" -> AndosikConfig.keystrokesJump = !AndosikConfig.keystrokesJump;
        }
        AndosikConfig.save();
    }

    @Override
    public boolean mouseClicked(double mouseX,double mouseY,int button){
        if(button!=0)return super.mouseClicked(mouseX,mouseY,button);
        int top=panelY+20,fx=contentX;
        int[] widths={92,92,92,92,112};
        String[] pages={"START","HUD","RUCH","WYGLĄD","NARZĘDZIA"};
        for(int i=0;i<widths.length;i++){if(inside(mouseX,mouseY,fx,top,widths[i],30)){page=pages[i];selectedId="";scroll=0;return true;}fx+=widths[i]+8;}
        int searchW=266,searchX=panelX+panelW-searchW-112;
        if(inside(mouseX,mouseY,searchX,top,searchW,30)){searchFocused=true;return true;}
        searchFocused=false;
        if(inside(mouseX,mouseY,panelX+79,panelY+62,49,43)){page="START";selectedId="";return true;}
        if(inside(mouseX,mouseY,panelX+140,panelY+62,49,43)){page="USTAWIENIA";selectedId="";return true;}
        if(!selectedId.isEmpty()){
            Module m=find(selectedId);int x=contentX,y=contentY+16,w=contentW;
            if(mouseY>=y-4&&mouseY<=y+22&&mouseX>=x&&mouseX<=x+190){selectedId="";return true;}
            if(m!=null&&m.ready()&&m.shortcut().isEmpty()&&inside(mouseX,mouseY,x+w-125,y+104,105,28)){toggle(m.id());return true;}
            if(m!=null&&hasOption(m.id())&&inside(mouseX,mouseY,x,y+192,w,38)){toggleOption(m.id());return true;}
            return true;
        }
        List<Module> shown=visibleModules();int columns=4,gap=10,cardW=(contentW-gap*3)/4,cardH=180,startY=contentY+45;
        int visibleRows=Math.max(1,(panelY+panelH-34-startY)/(cardH+10));
        for(int i=scroll*columns;i<shown.size()&&i<(scroll+visibleRows)*columns;i++){
            int local=i-scroll*columns,x=contentX+(local%columns)*(cardW+gap),y=startY+(local/columns)*(cardH+10);
            if(inside(mouseX,mouseY,x,y,cardW,cardH)){
                Module m=shown.get(i);
                if(m.ready()&&m.shortcut().isEmpty()&&mouseY>=y+cardH-53&&mouseX>=x+62)toggle(m.id());
                else selectedId=m.id();
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (!selectedId.isEmpty() || page.equals("START") || page.equals("USTAWIENIA")) return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        scroll = Math.max(0, scroll - (int)Math.signum(verticalAmount));
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocused && search.length() < 32 && !Character.isISOControl(chr)) { search += chr; scroll = 0; return true; }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && searchFocused && !search.isEmpty()) { search = search.substring(0, search.length() - 1); scroll = 0; return true; }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (!selectedId.isEmpty()) { selectedId = ""; return true; }
            if (searchFocused) { searchFocused = false; search = ""; return true; }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() { return false; }
}
