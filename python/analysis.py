import sys
import numpy as np
from PIL import Image
from skimage.metrics import peak_signal_noise_ratio, structural_similarity
import matplotlib.pyplot as plt
from scipy import stats
import os

def calculate_psnr(cover, stego):
    cover_array = np.array(cover, dtype=np.float64)
    stego_array = np.array(stego, dtype=np.float64)

    psnr = peak_signal_noise_ratio(cover_array, stego_array, data_range=255)

    return psnr

def calculate_ssim(cover, stego):
    cover_array = np.array(cover)
    stego_array = np.array(stego)

    ssim = structural_similarity(cover_array, stego_array, channel_axis=2, data_range=255)

    return ssim

def create_difference_map(cover, stego, output_path):
    cover_array = np.array(cover)
    stego_array = np.array(stego)

    diff = np.abs(cover_array.astype(np.int64) - stego_array.astype(np.int64))

    plt.figure(figsize=(15, 5))

    plt.subplot(131)
    plt.imshow(cover_array)
    plt.title("Original Image")
    plt.axis('off')

    plt.subplot(132)
    plt.imshow(stego_array)
    plt.title("Stego Image")
    plt.axis('off')

    plt.subplot(133)
    plt.imshow(diff, cmap='hot')
    plt.title("Difference Map |cover - stego|")
    plt.colorbar()
    plt.axis('off')

    plt.tight_layout()
    plt.savefig(output_path, dpi=150, bbox_inches='tight')
    plt.close()


def plot_histograms(cover, stego, output_path):
    cover_array = np.array(cover)
    stego_array = np.array(stego)

    fig, axes = plt.subplots(3, 2, figsize=(12, 10))
    colors = ['red', 'green', 'blue']
    channel_names = ['Red', 'Green', 'Blue']

    for i in range (3):
        axes[i, 0].hist(cover_array[:, :, i].ravel(), bins=256, range=(0, 256), color=colors[i], alpha=0.7)
        axes[i, 0].set_title(f'{channel_names[i]} Channel - Cover')
        axes[i, 0].set_xlabel('Pixel Value')
        axes[i, 0].set_ylabel('Frequency')

        axes[i, 1].hist(stego_array[:, :, i].ravel(), bins=256, range=(0, 256), color=colors[i], alpha=0.7)
        axes[i, 1].set_title(f'{channel_names[i]} Channel - Stego')
        axes[i, 1].set_xlabel('Pixel Value')
        axes[i, 1].set_ylabel('Frequency')

    plt.tight_layout()
    plt.savefig(output_path, dpi=150, bbox_inches='tight')
    plt.close()


def chi_square_test(image):
    image_array = np.array(image)

    chi_square_values = []
    p_values = []

    for channel in range(3):
        channel_data = image_array[:, :, channel].ravel()

        hist, _ = np.histogram(channel_data, bins=256, range=(0, 256))

        chi_square = 0
        pairs_count = 0

        for k in range(128):
            h_2k = hist[2*k]
            h_2k_plus1 = hist[2*k+1]

            h_bar = (h_2k + h_2k_plus1) / 2

            if h_bar > 0:
                chi_square += ((h_2k - h_bar)**2 + (h_2k_plus1 - h_bar)**2) / h_bar
                pairs_count += 1

        df = pairs_count - 1

        p_value = 1 - stats.chi2.cdf(chi_square, df) if df > 0 else 1.0

        chi_square_values.append(chi_square)
        p_values.append(p_value)

    return chi_square_values, p_values

def analyze_images(cover_path, stego_path, payload):
    try:
        cover = Image.open(cover_path)
        stego = Image.open(stego_path)
    except Exception as e:
        print(f"Image download error: {e}")
        return False

    image_name = cover_path.split('/')[-1].split('.')[0]

    os.makedirs('../results', exist_ok=True)

    psnr = calculate_psnr(cover, stego)
    ssim = calculate_ssim(cover, stego)

    diff_path = f'../results/{image_name}_difference_map_payload_{payload}.png'
    create_difference_map(cover, stego, diff_path)

    hist_path = f'../results/{image_name}_histogram_payload_{payload}.png'
    plot_histograms(cover, stego, hist_path)

    chi2_cover, p_cover = chi_square_test(cover)
    chi2_stego, p_stego = chi_square_test(stego)

    report = [f'PSNR: {psnr}',
              f'SSIM: {ssim}',
              f'chi2_cover: {chi2_cover}',
              f'chi2_stego: {chi2_stego}',
              f'p_cover: {p_cover}',
              f'p_stego: {p_stego}']

    with open(f'../results/{image_name}_report_{payload}.txt', 'w', encoding='utf-8') as f:
        f.write('\n'.join(report))

    return True

if __name__ == '__main__':
    if len(sys.argv) < 4:
        print("Usage: python analysis.py <cover> <stego> <payload>")
        sys.exit(1)

    cover_path = sys.argv[1]
    stego_path = sys.argv[2]
    payload = sys.argv[3]

    success = analyze_images(cover_path, stego_path, payload)

    sys.exit(0 if success else 1)