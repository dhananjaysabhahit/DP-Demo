# File: plot_results_png.py
# Usage: python plot_results_png.py results.csv
import sys, csv
import matplotlib.pyplot as plt

def read_rows(path):
    with open(path, newline='') as f:
        return list(csv.DictReader(f))

def F(r, k):  # typed getters
    return float(r[k])
def I(r, k):
    return int(r[k])

def main(csv_path):
    rows = read_rows(csv_path)
    elements   = [I(r, "elements") for r in rows]
    runtime_ms = [F(r, "runtime_ms") for r in rows]
    approx_mem = [I(r, "approx_memory_bytes") for r in rows]

    # Runtime vs size (log-log)
    plt.figure(figsize=(7.5, 4.5))
    plt.plot(elements, runtime_ms, marker='o', linewidth=2, color='navy')
    plt.xscale('log'); plt.yscale('log')
    plt.xlabel('Matrix size (elements: m × n)')
    plt.ylabel('Runtime (ms)')
    plt.title('Largest Zero Sub-Matrix: Runtime vs Size')
    plt.grid(True, which='both', ls='--', alpha=0.5)
    plt.tight_layout()
    plt.savefig('results/runtime_vs_size.png', dpi=220)
    plt.close()

    # Memory vs size (log-log)
    plt.figure(figsize=(7.5, 4.5))
    plt.plot(elements, approx_mem, marker='o', linewidth=2, color='darkgreen')
    plt.xscale('log'); plt.yscale('log')
    plt.xlabel('Matrix size (elements: m × n)')
    plt.ylabel('Approximate memory (bytes)')
    plt.title('Largest Zero Sub-Matrix: Memory vs Size')
    plt.grid(True, which='both', ls='--', alpha=0.5)
    plt.tight_layout()
    plt.savefig('results/memory_vs_size.png', dpi=220)
    plt.close()

    print("Saved PNGs: runtime_vs_size.png, memory_vs_size.png")

if __name__ == '__main__':
    main("results/problem2-results.csv")