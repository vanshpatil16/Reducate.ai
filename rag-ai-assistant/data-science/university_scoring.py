import csv
from pathlib import Path

WEIGHTS={"AI_DS_programs":25,"Infrastructure":20,"Research":20,"Industry":15,"Placement":10,"Digital":10}
ROOT=Path(__file__).resolve().parents[1]

def rank(input_csv, output_csv):
    output_csv=Path(output_csv)
    output_csv.parent.mkdir(parents=True,exist_ok=True)
    with open(input_csv,newline="",encoding="utf-8") as f:
        rows=list(csv.DictReader(f))
    ranked=[]
    for row in rows:
        features=[r for r in WEIGHTS if row.get(r,"").strip()]
        missing=[r for r in WEIGHTS if not row.get(r,"").strip()]
        if missing:
            row["final_score"]=""
            row["ranking"]=""
        else:
            score=sum(float(row[k])*WEIGHTS[k]/100 for k in WEIGHTS)
            row["final_score"]=round(score,2)
        row["missing_features"]=";".join(missing)
        ranked.append(row)
    available=[r for r in ranked if r["final_score"]!=""]
    available.sort(key=lambda r:float(r["final_score"]),reverse=True)
    for i,r in enumerate(available,1): r["ranking"]=i
    with open(output_csv,"w",newline="",encoding="utf-8") as f:
        fieldnames=list(ranked[0].keys())
        writer=csv.DictWriter(f,fieldnames=fieldnames);writer.writeheader();writer.writerows(ranked)
    print(f"Wrote {len(ranked)} universities; {len(available)} had sufficient complete evidence.")

if __name__=="__main__":
    rank(Path(__file__).parent/"data"/"universities_template.csv",ROOT/"data-science"/"evaluation"/"university_rankings.csv")
