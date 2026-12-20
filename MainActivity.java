                FrameLayout cell = new FrameLayout(this);

                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(76), 1);
                lp.setMargins(dp(2), dp(4), dp(2), dp(4));
                row.addView(cell, lp);

                if (n >= 1 && n <= count) {
                    LocalDate date = LocalDate.of(year, month + 1, n);

                    TextView tv = text(n + "\n" + shiftName(date), 12, 0xFF24343C, true);
                    tv.setGravity(Gravity.CENTER);
                    tv.setBackground(bg(shiftColor(date), 10));

                    if (date.equals(selected)) {
                        GradientDrawable outline = bg(shiftColor(date), 10);
                        outline.setStroke(dp(3), 0xFF245A78);
                        tv.setBackground(outline);
                    }

                    cell.addView(tv, new FrameLayout.LayoutParams(-1, -1));

                    tv.setOnClickListener(v -> {
                        selected = date;
                        updateShownMonth();
                        showEdit(date);
                        render();
                    });
Use o código com cuidado.
}
}
calendarGrid.addView(row);
}
}
private void showEdit(LocalDate date) {
List optList = Arrays.asList(
"Automático (ciclo)", "Dia", "Tarde", "Noite", "Folga"
);
CharSequence[] options = optList.toArray(new CharSequence[0]);
int current = overrides.containsKey(date.toString()) ? overrides.get(date.toString()) : -1;
int checked = current < 0 ? 0 : (current <= 1 ? 1 : current == 2 ? 2 : current == 3 ? 3 : 4);
new AlertDialog.Builder(this)
.setTitle("Alterar " + date.toString())
.setSingleChoiceItems(options, checked, (dialog, which) -> {
if (which == 0) {
overrides.remove(date.toString());
getPreferences(0).edit().remove(date.toString()).apply();
} else {
int idx = which == 1 ? 0 : which == 2 ? 2 : which == 3 ? 3 : 4;
overrides.put(date.toString(), idx);
getPreferences(0).edit().putInt(date.toString(), idx).apply();
}
dialog.dismiss();
render();
})
.setNegativeButton("Cancelar", null)
.show();
}
}
