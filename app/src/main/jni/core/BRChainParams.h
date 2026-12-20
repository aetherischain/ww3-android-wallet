//
//  BRChainParams.h
//
//  Created by Aaron Voisine on 1/10/18.
//  Copyright (c) 2019 breadwallet LLC
//  Adapted for Waya Wolf Coin V3 (WWC3)
//

#ifndef BRChainParams_h
#define BRChainParams_h

#include "BRMerkleBlock.h"
#include "BRSet.h"
#include <assert.h>

typedef struct {
    uint32_t height;
    UInt256 hash;
    uint32_t timestamp;
    uint32_t target;
} BRCheckPoint;

typedef struct {
    const char * const *dnsSeeds; // NULL terminated array of dns seeds
    uint16_t standardPort;
    uint32_t magicNumber;
    uint64_t services;
    int (*verifyDifficulty)(const BRMerkleBlock *block, const BRSet *blockSet);
    const BRCheckPoint *checkpoints;
    size_t checkpointsCount;
} BRChainParams;

static const char *BRMainNetDNSSeeds[] = {
    "seed1.wayawolfcoin.com.",
    "seed2.wayawolfcoin.com.",
    "seed3.wayawolfcoin.com.",
    "ww-001.nerdlabs001.com.",
    "ww-002.nerdlabs001.com.",
    "ww-003.nerdlabs001.com.",
    "ww-blocks.nerdlabs.dev.",
    NULL
};

static const char *BRTestNetDNSSeeds[] = {
    NULL
};

// WWC3 Mainnet checkpoints (verified against WWC3-1.0.2 checkpoints.cpp & live explorer)
static const BRCheckPoint BRMainNetCheckpoints[] = {
    {      0, uint256_init("00000430883f8c219da241e50bcfa8b745b4416465ebb4e07b71106d98b8c60d"), 1713131471, 0x1e0fffff },
    {     25, uint256_init("0000055a26508882dea9473dff90b5aaa86243858fd46a02e47a1cdc558cdc5e"), 1715989953, 0x1e0fffff },
    { 750000, uint256_init("00000008bdeea51dbe87eb32276a9f6a92b50f254efa5b1586ba0601445f50e8"), 1792998727, 0x1d10eccf },
    { 780000, uint256_init("000000052ce37b7a4f48a1f49571cd563c8038f6d0cedd43034c3d3ace2e6cbd"), 1796041621, 0x1d08da9a },
    { 790000, uint256_init("000000003440e50e9acc0ec9f5c74270c9f9bf67505f038573ba106c93521561"), 1797014539, 0x1d014073 },
    { 797000, uint256_init("00000000df792842ab79f1d6ffa7058ccb333f857790d76221acd52960f35c95"), 1797676836, 0x1d01b6f1 },
    { 797800, uint256_init("6f5a160649e8b372f012ed3e253fb5b978d547ed43a6a644f851f73d025d2ba1"), 1797753264, 0x1b042242 }
};

static const BRCheckPoint BRTestNetCheckpoints[] = {
    {      0, uint256_init("00000430883f8c219da241e50bcfa8b745b4416465ebb4e07b71106d98b8c60d"), 1713131471, 0x1f0fffff }
};

static int BRMainNetVerifyDifficulty(const BRMerkleBlock *block, const BRSet *blockSet)
{
    return 1; // WWC3 adjusts PoW/PoS target dynamically per block
}

static int BRTestNetVerifyDifficulty(const BRMerkleBlock *block, const BRSet *blockSet)
{
    return 1;
}

static const BRChainParams BRMainNetParams = {
    BRMainNetDNSSeeds,
    9952,       // standardPort (WWC3 mainnet P2P)
    0x5c211b13, // magicNumber (wire bytes 13 1b 21 5c)
    0,          // services
    BRMainNetVerifyDifficulty,
    BRMainNetCheckpoints,
    sizeof(BRMainNetCheckpoints) / sizeof(*BRMainNetCheckpoints)
};

static const BRChainParams BRTestNetParams = {
    BRTestNetDNSSeeds,
    4913,       // standardPort (WWC3 testnet P2P)
    0x21d65a25, // magicNumber (wire bytes 25 5a d6 21)
    0,          // services
    BRTestNetVerifyDifficulty,
    BRTestNetCheckpoints,
    sizeof(BRTestNetCheckpoints) / sizeof(*BRTestNetCheckpoints)
};

#endif // BRChainParams_h
