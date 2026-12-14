package fr.miage.kadi.prix.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import fr.miage.kadi.prix.application.port.in.BilanImport;
import fr.miage.kadi.prix.application.port.in.ReleveAImporter;
import fr.miage.kadi.prix.application.port.out.StockageDesImports;
import fr.miage.kadi.prix.domain.model.Montant;
import fr.miage.kadi.prix.domain.model.TypeDePreuve;
import fr.miage.kadi.prix.domain.model.UniteDePrix;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** L'import en masse avec un faux stockage : chaque enseigne, magasin et produit n'est demandé qu'une fois, les relevés vont par lots. */
class ImportServiceTest {

    private final FauxStockage stockage = new FauxStockage();
    private final ImportService service = new ImportService(stockage);

    @Test
    void les_releves_sont_ecrits_par_lots_de_1000() {
        List<ReleveAImporter> releves = new ArrayList<>();
        for (int i = 0; i < 2_500; i++) {
            releves.add(releve(String.valueOf(i), "node/1", "Lidl", "111"));
        }

        BilanImport bilan = service.importer(releves);

        assertThat(stockage.taillesDesLots).containsExactly(1_000, 1_000, 500);
        assertThat(bilan).isEqualTo(new BilanImport(2_500, 2_500, 0));
    }

    @Test
    void un_magasin_recoit_la_premiere_position_connue_meme_si_son_premier_releve_n_en_a_pas() {
        List<ReleveAImporter> releves = List.of(
                releve("1", "node/1", "Lidl", "111"),
                situe(releve("2", "node/1", "Lidl", "222"), "48.904123", "2.305679"),
                situe(releve("3", "node/1", "Lidl", "333"), "45.000000", "5.000000"),
                releve("4", "node/1", "Lidl", "444"));

        service.importer(releves);

        assertThat(stockage.positions).containsEntry("node/1", "48.904123;2.305679");
        // une fois pour le créer, une fois pour lui donner sa position : pas un appel par relevé
        assertThat(stockage.appelsMagasin).containsExactly("node/1", "node/1");
    }

    private static ReleveAImporter situe(ReleveAImporter r, String latitude, String longitude) {
        return new ReleveAImporter(r.source(), r.referenceExterne(), r.codeBarres(), r.libelleProduit(), r.referenceMagasin(),
                r.nomMagasin(), r.enseigne(), r.prix(), r.unite(), r.releveLe(), r.preuve(), r.contributeur(), r.enPromotion(),
                new BigDecimal(latitude), new BigDecimal(longitude));
    }

    private static ReleveAImporter releve(String reference, String magasin, String enseigne, String codeBarres) {
        return new ReleveAImporter("OPEN_PRICES", reference, codeBarres, "Produit " + codeBarres, magasin, "Magasin " + magasin,
                enseigne, Montant.de("1.25"), UniteDePrix.PIECE, Instant.parse("2026-11-01T11:00:00Z"), TypeDePreuve.ETIQUETTE,
                "openprices:abc", false, null, null);
    }

    /** Un faux stockage qui retient les appels et, comme la base, ignore un relevé déjà importé. */
    private static final class FauxStockage implements StockageDesImports {

        private final List<String> appelsEnseigne = new ArrayList<>();
        private final List<String> appelsMagasin = new ArrayList<>();
        private final List<String> appelsProduit = new ArrayList<>();
        private final List<Integer> taillesDesLots = new ArrayList<>();
        private final Map<String, Long> identifiants = new HashMap<>();
        private final Set<String> dejaImportes = new HashSet<>();
        /** Comme la base : une position reçue est gardée (la dernière reçue l'emporte). */
        private final Map<String, String> positions = new HashMap<>();

        @Override
        public long enseigne(String nom) {
            appelsEnseigne.add(nom);
            return identifiants.computeIfAbsent("e:" + nom, cle -> (long) identifiants.size() + 1);
        }

        @Override
        public long magasin(String referenceExterne, String nom, long enseigneId, BigDecimal latitude, BigDecimal longitude) {
            appelsMagasin.add(referenceExterne);
            if (latitude != null) {
                positions.put(referenceExterne, latitude.toPlainString() + ";" + longitude.toPlainString());
            }
            return identifiants.computeIfAbsent("m:" + referenceExterne, cle -> (long) identifiants.size() + 1);
        }

        @Override
        public long produit(String codeBarres, String libelle) {
            appelsProduit.add(codeBarres);
            return identifiants.computeIfAbsent("p:" + codeBarres, cle -> (long) identifiants.size() + 1);
        }

        @Override
        public int ajouterReleves(List<ReleveAEcrire> releves) {
            taillesDesLots.add(releves.size());
            return (int) releves.stream()
                    .filter(r -> dejaImportes.add(r.releve().source() + ":" + r.releve().referenceExterne()))
                    .count();
        }
    }
}
