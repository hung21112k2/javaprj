package org.example.javaprj.player;

import org.example.javaprj.indexer.Indexer;
import org.example.javaprj.indexer.IndexerRepository;
import org.example.javaprj.playerindex.PlayerIndex;
import org.example.javaprj.playerindex.PlayerIndexRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class PlayerService {

    private final PlayerRepository playerRepo;
    private final IndexerRepository indexRepo;
    private final PlayerIndexRepository piRepo;

    public PlayerService(PlayerRepository p, IndexerRepository i, PlayerIndexRepository pir) {
        this.playerRepo = p;
        this.indexRepo = i;
        this.piRepo = pir;
    }

    // --------- Helpers ---------
    private static int parseAgeInRange(String ageStr) {
        if (ageStr == null || ageStr.isBlank())
            throw new IllegalArgumentException("Age is required.");
        try {
            int a = Integer.parseInt(ageStr.trim());
            if (a < 5 || a > 100)
                throw new IllegalArgumentException("Age must be between 5 and 100.");
            return a;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Age must be a number.");
        }
    }

    private static void checkValueInRange(float v, Indexer idx) {
        if (idx == null) throw new IllegalArgumentException("Indexer not found");
        if (v < idx.getValueMin() || v > idx.getValueMax()) {
            throw new IllegalArgumentException(
                    "Value must be in range [" + idx.getValueMin() + ", " + idx.getValueMax()
                            + "] for index '" + idx.getName() + "'.");
        }
    }

    // --------- Queries ---------
    @Transactional(readOnly = true)
    public List<PlayerView> findAll() {
        return playerRepo.findAll().stream().map(p -> {
            Indexer idx = p.getIndexer(); // có thể là proxy hoặc null
            Integer idxId = (idx != null ? idx.getId() : null);
            String idxName = (idx != null ? idx.getName() : null);

            Float val = null;
            if (idx != null) {
                var maybeIdx = piRepo.findByPlayerAndIndexer(p, idx);
                val = maybeIdx.map(PlayerIndex::getValue).orElse(null);
            }

            return new PlayerView(
                    p.getId(), p.getName(), p.getFullName(), p.getAge(),
                    idxId, idxName, val
            );
        }).toList();
    }

    @Transactional(readOnly = true)
    public PlayerView findOne(Integer id) {
        var p = playerRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Player not found"));

        Indexer idx = p.getIndexer();
        Integer idxId = (idx != null ? idx.getId() : null);
        String idxName = (idx != null ? idx.getName() : null);

        Float val = null;
        if (idx != null) {
            var maybeIdx = piRepo.findByPlayerAndIndexer(p, idx);
            val = maybeIdx.map(PlayerIndex::getValue).orElse(null);
        }

        return new PlayerView(
                p.getId(), p.getName(), p.getFullName(), p.getAge(),
                idxId, idxName, val
        );
    }

    // --------- Commands ---------
    @Transactional
    public PlayerView create(PlayerRequest req) {
        if (req == null) throw new IllegalArgumentException("Body is required");
        if (req.name() == null || req.name().isBlank())
            throw new IllegalArgumentException("Name is required.");
        if (req.fullName() == null || req.fullName().isBlank())
            throw new IllegalArgumentException("Full name is required.");
        if (req.indexId() == null)
            throw new IllegalArgumentException("Indexer is required");
        if (req.indexValue() == null)
            throw new IllegalArgumentException("Index value is required");

        int age = parseAgeInRange(req.age());
        Indexer idx = indexRepo.findById(req.indexId())
                .orElseThrow(() -> new IllegalArgumentException("Indexer not found"));

        float v = req.indexValue();
        checkValueInRange(v, idx);

        Player p = new Player();
        p.setName(req.name().trim());
        p.setFullName(req.fullName().trim());
        p.setAge(String.valueOf(age));   // DB để VARCHAR(10)
        p.setIndexer(idx);
        p = playerRepo.save(p);

        PlayerIndex pi = piRepo.findByPlayerAndIndexer(p, idx).orElseGet(PlayerIndex::new);
        pi.setPlayer(p);
        pi.setIndexer(idx);
        pi.setValue(v);
        piRepo.save(pi);

        return findOne(p.getId());
    }

    @Transactional
    public PlayerView update(Integer id, PlayerRequest req) {
        if (req == null) throw new IllegalArgumentException("Body is required");
        Player p = playerRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Player not found"));

        if (req.name() != null && !req.name().isBlank())
            p.setName(req.name().trim());
        if (req.fullName() != null && !req.fullName().isBlank())
            p.setFullName(req.fullName().trim());
        if (req.age() != null)
            p.setAge(String.valueOf(parseAgeInRange(req.age())));

        // xử lý đổi indexer (nếu có)
        Indexer oldIdx = p.getIndexer();
        if (req.indexId() != null) {
            Indexer newIdx = indexRepo.findById(req.indexId())
                    .orElseThrow(() -> new IllegalArgumentException("Indexer not found"));
            if (oldIdx == null || !Objects.equals(oldIdx.getId(), newIdx.getId())) {
                p.setIndexer(newIdx);
                // dọn PlayerIndex cũ (nếu có) để tránh dư bản ghi cho index cũ
                if (oldIdx != null) {
                    piRepo.findByPlayerAndIndexer(p, oldIdx).ifPresent(piRepo::delete);
                }
            }
        }
        playerRepo.save(p);

        // cập nhật/ghi giá trị index (nếu có gửi)
        if (req.indexValue() != null) {
            Indexer idxForValue = p.getIndexer();               // có thể là indexer mới
            if (idxForValue == null) throw new IllegalArgumentException("Indexer is required");
            float v = req.indexValue();
            checkValueInRange(v, idxForValue);

            PlayerIndex pi = piRepo.findByPlayerAndIndexer(p, idxForValue).orElseGet(PlayerIndex::new);
            pi.setPlayer(p);
            pi.setIndexer(idxForValue);
            pi.setValue(v);
            piRepo.save(pi);
        }

        return findOne(p.getId());
    }

    @Transactional
    public void delete(Integer id) {
        // xóa các PlayerIndex liên quan (an toàn nếu FK chưa bật cascade)
        playerRepo.findById(id).ifPresent(p -> {
            Indexer idx = p.getIndexer();
            if (idx != null) {
                piRepo.findByPlayerAndIndexer(p, idx).ifPresent(piRepo::delete);
            }
        });
        playerRepo.deleteById(id);
    }
}
