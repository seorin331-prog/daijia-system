Set-Location "C:\Users\25013\daijia-system"
git init
git config user.email "seorin331-prog@users.noreply.github.com"
git config user.name "seorin331-prog"
git add .
Write-Host "Add complete"
git commit -m "init: daijia-system Spring Boot 3 microservices project"
gh repo create daijia-system --public --description "daijia-system Spring Boot 3 microservices" --source . --remote origin --push
Write-Host "Push complete"
