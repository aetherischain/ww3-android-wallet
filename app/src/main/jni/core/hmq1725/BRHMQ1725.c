#include "BRHMQ1725.h"
#include "sph_blake.h"
#include "sph_bmw.h"
#include "sph_groestl.h"
#include "sph_jh.h"
#include "sph_keccak.h"
#include "sph_skein.h"
#include "sph_luffa.h"
#include "sph_cubehash.h"
#include "sph_shavite.h"
#include "sph_simd.h"
#include "sph_echo.h"
#include "sph_hamsi.h"
#include "sph_fugue.h"
#include "sph_shabal.h"
#include "sph_whirlpool.h"
#include "sph_sha2.h"
#include "sph_haval.h"
#include <stdint.h>
#include <string.h>

void BRHMQ1725(void *md32, const void *data, size_t len)
{
    sph_blake512_context    ctx_blake;
    sph_bmw512_context      ctx_bmw;
    sph_groestl512_context  ctx_groestl;
    sph_jh512_context       ctx_jh;
    sph_keccak512_context   ctx_keccak;
    sph_skein512_context    ctx_skein;
    sph_luffa512_context    ctx_luffa;
    sph_cubehash512_context ctx_cubehash;
    sph_shavite512_context  ctx_shavite;
    sph_simd512_context     ctx_simd;
    sph_echo512_context     ctx_echo;
    sph_hamsi512_context    ctx_hamsi;
    sph_fugue512_context    ctx_fugue;
    sph_shabal512_context   ctx_shabal;
    sph_whirlpool_context   ctx_whirlpool;
    sph_sha512_context      ctx_sha2;
    sph_haval256_5_context  ctx_haval;

    static const unsigned char pblank[1] = { 0 };
    const uint8_t mask = 24;
    uint8_t hash[25][64];
    memset(hash, 0, sizeof(hash));

    sph_bmw512_init(&ctx_bmw);
    sph_bmw512(&ctx_bmw, (data && len > 0) ? data : pblank, len);
    sph_bmw512_close(&ctx_bmw, hash[0]);

    sph_whirlpool_init(&ctx_whirlpool);
    sph_whirlpool(&ctx_whirlpool, hash[0], 64);
    sph_whirlpool_close(&ctx_whirlpool, hash[1]);

    if ((hash[1][0] & mask) != 0) {
        sph_groestl512_init(&ctx_groestl);
        sph_groestl512(&ctx_groestl, hash[1], 64);
        sph_groestl512_close(&ctx_groestl, hash[2]);
    } else {
        sph_skein512_init(&ctx_skein);
        sph_skein512(&ctx_skein, hash[1], 64);
        sph_skein512_close(&ctx_skein, hash[2]);
    }

    sph_jh512_init(&ctx_jh);
    sph_jh512(&ctx_jh, hash[2], 64);
    sph_jh512_close(&ctx_jh, hash[3]);

    sph_keccak512_init(&ctx_keccak);
    sph_keccak512(&ctx_keccak, hash[3], 64);
    sph_keccak512_close(&ctx_keccak, hash[4]);

    if ((hash[4][0] & mask) != 0) {
        sph_blake512_init(&ctx_blake);
        sph_blake512(&ctx_blake, hash[4], 64);
        sph_blake512_close(&ctx_blake, hash[5]);
    } else {
        sph_bmw512_init(&ctx_bmw);
        sph_bmw512(&ctx_bmw, hash[4], 64);
        sph_bmw512_close(&ctx_bmw, hash[5]);
    }

    sph_luffa512_init(&ctx_luffa);
    sph_luffa512(&ctx_luffa, hash[5], 64);
    sph_luffa512_close(&ctx_luffa, hash[6]);

    sph_cubehash512_init(&ctx_cubehash);
    sph_cubehash512(&ctx_cubehash, hash[6], 64);
    sph_cubehash512_close(&ctx_cubehash, hash[7]);

    if ((hash[7][0] & mask) != 0) {
        sph_keccak512_init(&ctx_keccak);
        sph_keccak512(&ctx_keccak, hash[7], 64);
        sph_keccak512_close(&ctx_keccak, hash[8]);
    } else {
        sph_jh512_init(&ctx_jh);
        sph_jh512(&ctx_jh, hash[7], 64);
        sph_jh512_close(&ctx_jh, hash[8]);
    }

    sph_shavite512_init(&ctx_shavite);
    sph_shavite512(&ctx_shavite, hash[8], 64);
    sph_shavite512_close(&ctx_shavite, hash[9]);

    sph_simd512_init(&ctx_simd);
    sph_simd512(&ctx_simd, hash[9], 64);
    sph_simd512_close(&ctx_simd, hash[10]);

    if ((hash[10][0] & mask) != 0) {
        sph_whirlpool_init(&ctx_whirlpool);
        sph_whirlpool(&ctx_whirlpool, hash[10], 64);
        sph_whirlpool_close(&ctx_whirlpool, hash[11]);
    } else {
        sph_haval256_5_init(&ctx_haval);
        sph_haval256_5(&ctx_haval, hash[10], 64);
        sph_haval256_5_close(&ctx_haval, hash[11]);
    }

    sph_echo512_init(&ctx_echo);
    sph_echo512(&ctx_echo, hash[11], 64);
    sph_echo512_close(&ctx_echo, hash[12]);

    sph_blake512_init(&ctx_blake);
    sph_blake512(&ctx_blake, hash[12], 64);
    sph_blake512_close(&ctx_blake, hash[13]);

    if ((hash[13][0] & mask) != 0) {
        sph_shavite512_init(&ctx_shavite);
        sph_shavite512(&ctx_shavite, hash[13], 64);
        sph_shavite512_close(&ctx_shavite, hash[14]);
    } else {
        sph_luffa512_init(&ctx_luffa);
        sph_luffa512(&ctx_luffa, hash[13], 64);
        sph_luffa512_close(&ctx_luffa, hash[14]);
    }

    sph_hamsi512_init(&ctx_hamsi);
    sph_hamsi512(&ctx_hamsi, hash[14], 64);
    sph_hamsi512_close(&ctx_hamsi, hash[15]);

    sph_fugue512_init(&ctx_fugue);
    sph_fugue512(&ctx_fugue, hash[15], 64);
    sph_fugue512_close(&ctx_fugue, hash[16]);

    if ((hash[16][0] & mask) != 0) {
        sph_echo512_init(&ctx_echo);
        sph_echo512(&ctx_echo, hash[16], 64);
        sph_echo512_close(&ctx_echo, hash[17]);
    } else {
        sph_simd512_init(&ctx_simd);
        sph_simd512(&ctx_simd, hash[16], 64);
        sph_simd512_close(&ctx_simd, hash[17]);
    }

    sph_shabal512_init(&ctx_shabal);
    sph_shabal512(&ctx_shabal, hash[17], 64);
    sph_shabal512_close(&ctx_shabal, hash[18]);

    sph_whirlpool_init(&ctx_whirlpool);
    sph_whirlpool(&ctx_whirlpool, hash[18], 64);
    sph_whirlpool_close(&ctx_whirlpool, hash[19]);

    if ((hash[19][0] & mask) != 0) {
        sph_fugue512_init(&ctx_fugue);
        sph_fugue512(&ctx_fugue, hash[19], 64);
        sph_fugue512_close(&ctx_fugue, hash[20]);
    } else {
        sph_sha512_init(&ctx_sha2);
        sph_sha512(&ctx_sha2, hash[19], 64);
        sph_sha512_close(&ctx_sha2, hash[20]);
    }

    sph_groestl512_init(&ctx_groestl);
    sph_groestl512(&ctx_groestl, hash[20], 64);
    sph_groestl512_close(&ctx_groestl, hash[21]);

    sph_sha512_init(&ctx_sha2);
    sph_sha512(&ctx_sha2, hash[21], 64);
    sph_sha512_close(&ctx_sha2, hash[22]);

    if ((hash[22][0] & mask) != 0) {
        sph_haval256_5_init(&ctx_haval);
        sph_haval256_5(&ctx_haval, hash[22], 64);
        sph_haval256_5_close(&ctx_haval, hash[23]);
    } else {
        sph_whirlpool_init(&ctx_whirlpool);
        sph_whirlpool(&ctx_whirlpool, hash[22], 64);
        sph_whirlpool_close(&ctx_whirlpool, hash[23]);
    }

    sph_bmw512_init(&ctx_bmw);
    sph_bmw512(&ctx_bmw, hash[23], 64);
    sph_bmw512_close(&ctx_bmw, hash[24]);

    memcpy(md32, hash[24], 32);
}
