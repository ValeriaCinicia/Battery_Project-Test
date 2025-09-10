import csv
import requests
import re

def estrai_valori_da_descrizione(descrizione):
    capacita = None
    tensione = None

    match_mAh = re.search(r'(\d{3,5})\s*mAh', descrizione, re.IGNORECASE)
    match_Ah = re.search(r'(\d+(?:[\.,]\d+)?)\s*Ah', descrizione, re.IGNORECASE)

    if match_mAh:
        capacita = int(match_mAh.group(1))
    elif match_Ah:
        capacita = int(float(match_Ah.group(1).replace(',', '.')) * 1000)

    match_volt = re.search(r'(\d+(?:[\.,]\d+)?)\s*[Vv]', descrizione)
    if match_volt:
        tensione = float(match_volt.group(1).replace(',', '.'))

    return capacita, tensione

API_URL = "http://localhost:8000/api/celle"

celle = []

with open("batteryjunction_18650.csv", newline='', encoding='utf-8') as csvfile:
    reader = csv.DictReader(csvfile)
    for row in reader:
        try:
            nome = row['Nome']
            prezzo = float(row['Prezzo'].replace('$', '').strip())
            link = row['Link']
            image = row['Immagine']

            # ✅ Indentazione corretta qui
            capacita, tensione = estrai_valori_da_descrizione(nome)

            cella = {
                "codice": nome,
                "tipologia": "18650",
                "capacita": capacita,
                "tensioneNominale": tensione,
                "prezzoMedio": prezzo,
                "descrizione": nome,
                "rivenditore": "BatteryJunction",
                "urlImage": image
            }

            celle.append(cella)

        except Exception as e:
            print(f"Errore su riga: {row} → {e}")

if celle:
    response = requests.post(API_URL, json=celle)
    print(f"✅ Risposta: {response.status_code} - {response.text}")
else:
    print("❌ Nessuna cella da inviare.")
