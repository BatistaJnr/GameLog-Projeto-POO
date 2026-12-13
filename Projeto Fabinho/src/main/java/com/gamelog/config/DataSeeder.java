package com.gamelog.config;

import com.gamelog.domain.Game;
import com.gamelog.domain.GameList;
import com.gamelog.domain.enums.BacklogStatus;
import com.gamelog.domain.enums.Priority;
import com.gamelog.repository.GameRepository;
import com.gamelog.service.BacklogService;
import com.gamelog.service.DiaryService;
import com.gamelog.service.GameCatalogService;
import com.gamelog.service.GameListService;
import com.gamelog.service.ReviewService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final GameRepository gameRepository;
    private final GameCatalogService gameCatalogService;
    private final BacklogService backlogService;
    private final ReviewService reviewService;
    private final GameListService gameListService;
    private final DiaryService diaryService;

    public DataSeeder(GameRepository gameRepository,
                      GameCatalogService gameCatalogService,
                      BacklogService backlogService,
                      ReviewService reviewService,
                      GameListService gameListService,
                      DiaryService diaryService) {
        this.gameRepository = gameRepository;
        this.gameCatalogService = gameCatalogService;
        this.backlogService = backlogService;
        this.reviewService = reviewService;
        this.gameListService = gameListService;
        this.diaryService = diaryService;
    }

    @Override
    public void run(String... args) {
        if (gameRepository.count() >= 30 && !backlogService.listBacklog(null).isEmpty()) {
            return;
        }

        List<GameSeed> seeds = List.of(
                new GameSeed("Elden Ring", "https://images.igdb.com/igdb/image/upload/t_cover_big/co4jni.jpg",
                        "RPG de ação e fantasia sombria em mundo aberto dirigido por Hidetaka Miyazaki.", 2022, "RPG, Ação, Soulslike", "PC, PS5, Xbox Series X|S"),
                new GameSeed("Hollow Knight", "https://images.igdb.com/igdb/image/upload/t_cover_big/cobfzp.jpg",
                        "Aventura metroidvania em 2D pelo reino em ruínas de Hallownest.", 2017, "Metroidvania, Indie, Aventura", "PC, Switch, PS4, Xbox One"),
                new GameSeed("Chrono Trigger", "https://images.igdb.com/igdb/image/upload/t_cover_big/co3p7d.jpg",
                        "Clássico RPG de viagem no tempo desenvolvido pela Dream Team da Square.", 1995, "JRPG, Aventura", "SNES, PC, DS"),
                new GameSeed("Hades", "https://images.igdb.com/igdb/image/upload/t_cover_big/co39vc.jpg",
                        "Roguelike de ação acelerada onde você tenta escapar do submundo grego.", 2020, "Roguelike, Ação, Indie", "PC, Switch, PS5, Xbox"),
                new GameSeed("Baldur's Gate 3", "https://images.igdb.com/igdb/image/upload/t_cover_big/co670h.jpg",
                        "RPG baseado em Dungeons & Dragons com liberdade narrativa sem precedentes.", 2023, "RPG, Estratégia, Turnos", "PC, PS5, Xbox Series X|S"),
                new GameSeed("The Witcher 3: Wild Hunt", "https://images.igdb.com/igdb/image/upload/t_cover_big/co1wyy.jpg",
                        "Acompanhe Geralt de Rívia em busca de Ciri em um mundo aberto vivo e implacável.", 2015, "RPG, Ação, Mundo Aberto", "PC, PS5, Xbox, Switch"),
                new GameSeed("Red Dead Redemption 2", "https://images.igdb.com/igdb/image/upload/t_cover_big/co1q1f.jpg",
                        "Épico de faroeste sobre Arthur Morgan e o declínio da gangue Van der Linde.", 2018, "Ação, Aventura, Mundo Aberto", "PC, PS4, Xbox One"),
                new GameSeed("Celeste", "https://images.igdb.com/igdb/image/upload/t_cover_big/co3byy.jpg",
                        "Plataforma de precisão emocionante sobre superar desafios internos na Montanha Celeste.", 2018, "Plataforma, Indie", "PC, Switch, PS4, Xbox"),
                new GameSeed("God of War Ragnarök", "https://images.igdb.com/igdb/image/upload/t_cover_big/co5s5v.jpg",
                        "Kratos e Atreus enfrentam os deuses nórdicos enquanto o Ragnarök se aproxima.", 2022, "Ação, Aventura", "PS5, PS4, PC"),
                new GameSeed("Persona 5 Royal", "https://images.igdb.com/igdb/image/upload/t_cover_big/co1nic.jpg",
                        "Liderando os Phantom Thieves, mude o coração de adultos corruptos em Tóquio.", 2019, "JRPG, Social Sim", "PS5, PC, Switch, Xbox"),
                new GameSeed("Sekiro: Shadows Die Twice", "https://images.igdb.com/igdb/image/upload/t_cover_big/co2a23.jpg",
                        "Combate visceral de espadas no Japão feudal da era Sengoku.", 2019, "Ação, Soulslike", "PC, PS4, Xbox One"),
                new GameSeed("Cyberpunk 2077", "https://images.igdb.com/igdb/image/upload/t_cover_big/co7497.jpg",
                        "RPG futurista em Night City, uma megalópole obcecada por poder e modificações corporais.", 2020, "RPG, FPS, Mundo Aberto", "PC, PS5, Xbox Series X|S"),
                new GameSeed("Disco Elysium", "https://images.igdb.com/igdb/image/upload/t_cover_big/co1sfj.jpg",
                        "RPG investigativo revolucionário focado em diálogos, psicologia e escolhas.", 2019, "RPG, Narrativa, Indie", "PC, PS5, Switch, Xbox"),
                new GameSeed("Dark Souls III", "https://images.igdb.com/igdb/image/upload/t_cover_big/co1vcf.jpg",
                        "O capítulo final da trilogia Dark Souls com chefes épicos e atmosfera sombria.", 2016, "RPG, Soulslike", "PC, PS4, Xbox One"),
                new GameSeed("Bloodborne", "https://images.igdb.com/igdb/image/upload/t_cover_big/co1rba.jpg",
                        "Caça gótica e horror cósmico pelas ruas amaldiçoadas de Yharnam.", 2015, "RPG, Soulslike, Terror", "PS4"),
                new GameSeed("The Legend of Zelda: Tears of the Kingdom", "https://images.igdb.com/igdb/image/upload/t_cover_big/co5vmg.jpg",
                        "Explore os céus e profundezas de Hyrule com liberdade criativa total.", 2023, "Ação, Aventura", "Nintendo Switch"),
                new GameSeed("The Last of Us Part II", "https://images.igdb.com/igdb/image/upload/t_cover_big/co5ziw.jpg",
                        "Uma jornada intensa sobre sobrevivência, perda e vingança em um mundo pós-pandêmico.", 2020, "Ação, Aventura, Narrativa", "PS4, PS5"),
                new GameSeed("Resident Evil 4", "https://images.igdb.com/igdb/image/upload/t_cover_big/co6bo0.jpg",
                        "Remake moderno do clássico de survival horror estrelado por Leon S. Kennedy.", 2023, "Survival Horror, Ação", "PC, PS5, Xbox Series X|S"),
                new GameSeed("Outer Wilds", "https://images.igdb.com/igdb/image/upload/t_cover_big/co1lv7.jpg",
                        "Mistério espacial em um sistema solar preso em um loop temporal de 22 minutos.", 2019, "Exploração, Indie, Puzzle", "PC, PS5, Switch, Xbox"),
                new GameSeed("Portal 2", "https://images.igdb.com/igdb/image/upload/t_cover_big/co1rs4.jpg",
                        "Quebra-cabeças brilhantes com física de portais e humor ácido da GLaDOS.", 2011, "Puzzle, FPS", "PC, Switch, PS3, Xbox 360"),
                new GameSeed("Stardew Valley", "https://images.igdb.com/igdb/image/upload/t_cover_big/xrpmydnu9rpxvxfjkiu7.jpg",
                        "Construa a fazenda dos seus sonhos, faça amizades e explore cavernas.", 2016, "Simulação, RPG, Indie", "PC, Switch, PS4, Mobile"),
                new GameSeed("NieR:Automata", "https://images.igdb.com/igdb/image/upload/t_cover_big/co5v20.jpg",
                        "Androides lutam pela retomada da Terra em uma história filosófica inesquecível.", 2017, "RPG, Hack and Slash", "PC, PS4, Switch, Xbox"),
                new GameSeed("Silent Hill 2", "https://images.igdb.com/igdb/image/upload/t_cover_big/co89v2.jpg",
                        "Terror psicológico profundo na cidade coberta por névoa de Silent Hill.", 2024, "Terror, Survival Horror", "PC, PS5"),
                new GameSeed("Clair Obscur: Expedition 33", "https://images.igdb.com/igdb/image/upload/t_cover_big/co8j02.jpg",
                        "RPG por turnos com estética Belle Époque e combate reativo em tempo real.", 2025, "RPG, Turnos", "PC, PS5, Xbox Series X|S"),
                new GameSeed("Metaphor: ReFantazio", "https://images.igdb.com/igdb/image/upload/t_cover_big/co8d9t.jpg",
                        "Fantasia épica dos criadores de Persona sobre uma eleição real pelo trono.", 2024, "JRPG, Turnos", "PC, PS5, Xbox Series X|S"),
                new GameSeed("Astro Bot", "https://images.igdb.com/igdb/image/upload/t_cover_big/co876p.jpg",
                        "Plataforma 3D vibrante celebrando a história do PlayStation.", 2024, "Plataforma, Aventura", "PS5"),
                new GameSeed("Black Myth: Wukong", "https://images.igdb.com/igdb/image/upload/t_cover_big/co8h3y.jpg",
                        "RPG de ação inspirado na mitologia chinesa de Jornada ao Oeste.", 2024, "RPG, Ação", "PC, PS5"),
                new GameSeed("Doom Eternal", "https://images.igdb.com/igdb/image/upload/t_cover_big/co1m77.jpg",
                        "FPS frenético onde o Doom Slayer enfrenta legiões demoníacas.", 2020, "FPS, Ação", "PC, PS5, Xbox, Switch"),
                new GameSeed("Cuphead", "https://images.igdb.com/igdb/image/upload/t_cover_big/co1rcf.jpg",
                        "Run and gun desafiador com animação desenhada à mão estilo anos 1930.", 2017, "Ação, Plataforma, Indie", "PC, Switch, PS4, Xbox"),
                new GameSeed("Death Stranding", "https://images.igdb.com/igdb/image/upload/t_cover_big/co1syk.jpg",
                        "Reconecte uma América fragmentada na jornada singular de Sam Bridges.", 2019, "Ação, Aventura", "PC, PS5, PS4")
        );

        boolean hadGames = gameRepository.count() > 0;
        List<Game> existing = gameRepository.findAll();
        for (GameSeed s : seeds) {
            boolean exists = existing.stream().anyMatch(g -> g.getTitle().equalsIgnoreCase(s.title()));
            if (!exists) {
                gameCatalogService.createManualGame(s.title(), s.coverUrl(), s.summary(), s.year(), s.genres(), s.platforms());
            }
        }

        if (!backlogService.listBacklog(null).isEmpty()) {
            return;
        }

        List<Game> all = gameRepository.findAll();
        Game elden = all.get(0);
        Game hollow = all.get(1);
        Game chrono = all.get(2);
        Game hades = all.get(3);
        Game bg3 = all.get(4);
        Game witcher = all.get(5);
        Game rdr2 = all.get(6);
        Game celeste = all.get(7);
        Game sekiro = all.get(10);
        Game disco = all.get(12);

        backlogService.addToBacklog(elden.getId(), BacklogStatus.COMPLETED, Priority.HIGH, "Platinado com 110h!");
        backlogService.addToBacklog(hollow.getId(), BacklogStatus.PLAYING, Priority.HIGH, "Explorando a Cidade das Lágrimas.");
        backlogService.addToBacklog(bg3.getId(), BacklogStatus.WANT_TO_PLAY, Priority.MEDIUM, "Jogar em co-op no fim de semana.");
        backlogService.addToBacklog(hades.getId(), BacklogStatus.ON_HOLD, Priority.LOW, "Falta derrotar o chefe final no calor 16.");
        backlogService.addToBacklog(rdr2.getId(), BacklogStatus.WANT_TO_PLAY, Priority.HIGH, "Começar nas férias.");
        backlogService.addToBacklog(sekiro.getId(), BacklogStatus.COMPLETED, Priority.HIGH, "Isshin derrotado!");

        reviewService.createReview(elden.getId(), 5, "Obra-prima absoluta", "Cada canto do mapa recompensa a curiosidade. Chefes memoráveis e build variety absurda.", "PC", true);
        reviewService.createReview(chrono.getId(), 5, "Atemporal até hoje", "Ritmo perfeito, trilha sonora inesquecível e múltiplos finais.", "PC", true);
        reviewService.createReview(celeste.getId(), 5, "Plataforma perfeita", "Dificuldade justa e história tocante.", "Switch", true);
        reviewService.createReview(witcher.getId(), 4, "Narrativa impecável", "As missões secundárias têm mais qualidade que muitos jogos inteiros.", "PC", true);
        reviewService.createReview(disco.getId(), 4, "Escrita genial", "Um dos melhores roteiros já feitos nos videogames.", "PC", true);
        reviewService.createReview(hades.getId(), 3, "Divertido, mas repetitivo depois de 30h", "Combate excelente, porém a progressão fica lenta no endgame.", "PC", true);

        GameList favoritos = gameListService.createList("Favoritos de Todos os Tempos", "Jogos que marcaram minha vida.");
        gameListService.addGameToList(favoritos.getId(), elden.getId());
        gameListService.addGameToList(favoritos.getId(), chrono.getId());
        gameListService.addGameToList(favoritos.getId(), hollow.getId());
        gameListService.addGameToList(favoritos.getId(), celeste.getId());

        GameList indies = gameListService.createList("Indies Imperdíveis", "Pérolas independentes com arte e gameplay incríveis.");
        gameListService.addGameToList(indies.getId(), hollow.getId());
        gameListService.addGameToList(indies.getId(), hades.getId());
        gameListService.addGameToList(indies.getId(), celeste.getId());

        diaryService.logPlaySession(hollow.getId(), "Derrotei os Mantis Lords sem tomar dano!", 2.5, LocalDateTime.now().minusDays(1));
        diaryService.logPlaySession(elden.getId(), "Ajudei amigos a derrotar a Malenia.", 1.5, LocalDateTime.now().minusHours(4));
        diaryService.logPlaySession(sekiro.getId(), "Treinando parry contra Genichiro.", 2.0, LocalDateTime.now().minusDays(3));
    }

    private record GameSeed(String title, String coverUrl, String summary, int year, String genres, String platforms) {
    }
}
