#ifndef BRHMQ1725_h
#define BRHMQ1725_h

#include <stddef.h>

#ifdef __cplusplus
extern "C" {
#endif

// Computes the 256-bit (32-byte) HMQ1725 hash of data[0..len-1] into md32.
void BRHMQ1725(void *md32, const void *data, size_t len);

#ifdef __cplusplus
}
#endif

#endif // BRHMQ1725_h
