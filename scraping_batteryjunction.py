import time
import csv
from selenium import webdriver
from selenium.webdriver.common.by import By
from selenium.webdriver.chrome.options import Options
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC

# Configura le opzioni di Chrome
options = Options()
options.add_argument("--start-maximized")
# options.add_argument("--headless")  # Decommenta per eseguire in modalità headless

# Inizializza il driver
driver = webdriver.Chrome(options=options)

try:
    # Naviga alla pagina delle batterie 18650
    url = "https://www.batteryjunction.com/batteries/shop-by-size/18650"
    driver.get(url)

    wait = WebDriverWait(driver, 10)

    # Accetta i cookie se il popup è presente
    try:
        accept_cookies_button = wait.until(EC.element_to_be_clickable((By.ID, "onetrust-accept-btn-handler")))
        accept_cookies_button.click()
        print("✅ Cookie accettati")
    except:
        print("⚠️ Nessun popup cookie trovato o errore")

    # Attendi il caricamento dei prodotti
    wait.until(EC.presence_of_all_elements_located((By.CSS_SELECTOR, ".product-item-info")))

    # Estrai le informazioni sui prodotti
    products = driver.find_elements(By.CSS_SELECTOR, ".product-item-info")
    data = []

    for product in products:
        try:
            name = product.find_element(By.CSS_SELECTOR, ".product-item-link").text.strip()
        except:
            name = "N/A"
        try:
            price = product.find_element(By.CSS_SELECTOR, ".price").text.strip()
        except:
            price = "N/A"
        try:
            link = product.find_element(By.CSS_SELECTOR, ".product-item-link").get_attribute("href")
        except:
            link = "N/A"
        try:
            raw_image = product.find_element(By.CSS_SELECTOR, "img.product-image-photo").get_attribute("src")
            if "/cache/" in raw_image:
                base_part = raw_image.split("/media/catalog/product/cache/")[1]
                second_part = base_part.split("/", 1)[1]
                image = "https://www.batteryjunction.com/media/catalog/product/" + second_part
            else:
                image = raw_image
        except:
            image = ""

        data.append({
            "Nome": name,
            "Prezzo": price,
            "Link": link,
            "Immagine": image
        })

    # Salva i dati in un file CSV
    with open("batteryjunction_18650.csv", "w", newline="", encoding="utf-8") as csvfile:
        fieldnames = ["Nome", "Prezzo", "Link", "Immagine"]
        writer = csv.DictWriter(csvfile, fieldnames=fieldnames)
        writer.writeheader()
        for item in data:
            writer.writerow(item)

    print("✅ Dati salvati in 'batteryjunction_18650.csv'")

except Exception as e:
    print(f"❌ Errore durante lo scraping: {e}")

finally:
    driver.quit()
