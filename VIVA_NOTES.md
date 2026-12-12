# Viva quick notes
**Porta**: 1563, 13 reciprocal alphabets, key pairs AB..YZ. A-M -> N-Z and back. Same function encrypts and decrypts. Break: Kasiski/IC for key length, then frequency per column. Key space is small for short keys.
**Baconian**: 1605, letter -> 5 symbols (A/B), 5-bit binary. 24-letter (I=J,U=V) vs 26-letter. Original use is steganography with two typefaces. No real key, so it breaks by pattern recognition. Fix: encrypt first, then encode.
**Four-Square**: 1902 Delastelle, digraphs, 4 squares (2 plain, 2 keyed). Key space (25!)^2, about 2.4e50. Weakness: digraph statistics, known plaintext, hill climbing. Keyword squares are weak.
**Trifid**: 1901 Delastelle, 3x3x3 cube of 27 symbols, each letter = 3 digits, blocks of "period", digits rewritten in 3 rows then read in triples. Fractionation + transposition gives diffusion over 3 letters. Longer period = stronger.
**Attack demo**: scores each guess by common English trigrams/bigrams, so it works best with 40+ letters.
**Why not use these today?** Tiny key spaces or structure leaks. Use AES-GCM / ChaCha20-Poly1305.
