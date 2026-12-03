# Connect Drive no Kubernetes: primeiro laboratório

Pacote preparado para Docker Desktop com Kubernetes **kubeadm**, um node e a imagem local **connect-drive:1.0**. Repositório de referência: https://github.com/Danieldiaxf/Connect-Drive/tree/development (arquivos consultados em 30/11/2026).

Este laboratório usa a aplicação atual, com frontend Angular servido pelo Spring Boot, PostgreSQL 18 e migrations Flyway. O banco criado aqui é separado do banco do Docker Compose: dados existentes não são importados. A aplicação executará as migrations já presentes na imagem, incluindo os dados iniciais previstos no projeto.

## 1. Coloque a pasta no projeto

Extraia o ZIP e copie a pasta `k8s` para a raiz do Connect-Drive, ao lado de `Dockerfile`, `docker-compose.yml` e `connect`.

No PowerShell aberto nessa raiz, confirme a imagem e o cluster:

```powershell
docker image ls connect-drive
kubectl --context docker-desktop get nodes
```

A imagem deve ter a tag `1.0`, e o node deve estar `Ready`. Os comandos deste guia sempre indicam o contexto local explicitamente.

## 2. Envie os recursos ao cluster

```powershell
kubectl --context docker-desktop apply -f .\k8s\
```

`apply` lê os YAMLs e pede ao Kubernetes que mantenha o estado descrito. Ele não constrói a imagem. Mensagens `created`, `configured` e `unchanged` indicam operações aceitas, mas ainda não confirmam que a aplicação está pronta.

O Secret incluído contém uma senha fictícia, pública e exclusiva para este laboratório. Não use esses valores em produção. Um Secret não torna segura uma senha publicada no Git; Base64 também não é criptografia. Para um ambiente real, as credenciais devem ser fornecidas separadamente.

## 3. Aguarde banco e aplicação

Execute um comando por vez. Se houver erro ou timeout, consulte a seção de diagnóstico antes de continuar.

```powershell
kubectl --context docker-desktop -n connect-drive rollout status statefulset/postgres --timeout=300s
kubectl --context docker-desktop -n connect-drive rollout status deployment/connect-drive --timeout=300s
kubectl --context docker-desktop -n connect-drive get pods,svc,pvc
```

O esperado é `postgres-0` e um Pod `connect-drive-...` com **READY 1/1** e **STATUS Running**. O PVC `dados-postgres-0` deve estar `Bound`. Durante a primeira inicialização, a aplicação pode ficar em `Init:0/1` enquanto o PostgreSQL é baixado e inicializado.

## 4. Abra a aplicação

```powershell
kubectl --context docker-desktop -n connect-drive port-forward service/connect-drive 8081:80
```

Mantenha esse terminal aberto e acesse **http://localhost:8081**. Em outro terminal, você pode conferir a API:

```powershell
Invoke-RestMethod http://localhost:8081/instrutor/sexo/MASCULINO
```

`8081` é a porta no seu computador, `80` é a porta do Service e `8080` é a porta da aplicação no Pod. O encaminhamento fica limitado ao computador local por padrão. O Service ClusterIP oferece acesso interno; o port-forward cria o acesso temporário pelo terminal.

Use dados fictícios para cadastrar um aluno e consultá-lo pela interface. `Ctrl+C` encerra apenas o port-forward; os Pods continuam funcionando.

## O que cada arquivo faz

| Arquivo | Papel |
|---|---|
| `00-namespace.yaml` | Agrupa o laboratório no namespace `connect-drive`. |
| `01-configmap.yaml` | Define banco, endereço JDBC, porta e configurações não secretas. |
| `02-secret.yaml` | Fornece usuário e senha de demonstração ao banco e à aplicação. |
| `03-postgres.yaml` | Cria o Service do banco, um StatefulSet com uma instância e um pedido de volume persistente de 2 GiB. |
| `04-deployment.yaml` | Mantém uma réplica da aplicação, espera o banco e configura as verificações de saúde e a atualização gradual. |
| `05-service.yaml` | Seleciona os Pods da aplicação pelo label `app: connect-drive` e encaminha da porta 80 para a porta nomeada `http` (8080). |

A aplicação usa `jdbc:postgresql://postgres:5432/connectdrive`. Nesse endereço, `postgres` é o DNS do Service do banco no mesmo namespace. `localhost` dentro do Pod da aplicação apontaria para o próprio Pod, não para o PostgreSQL.

O Service do PostgreSQL é headless (`clusterIP: None`): tem nome DNS estável, mas não um IP virtual fixo; o DNS resolve o Pod pronto do banco. O Service da aplicação é um ClusterIP comum.

O PostgreSQL 18 monta o volume em `/var/lib/postgresql`. O PVC usa a StorageClass padrão do Docker Desktop. Isso permite reutilizar os dados quando o Pod é recriado. Não substitui backup e não garante recuperação após apagar o PVC, o namespace, o cluster ou os dados do Docker Desktop.

As verificações de saúde são adequadas a este primeiro laboratório: o banco responde ao `pg_isready`; a API aguarda a abertura da porta na inicialização e sua readiness usa uma rota real de consulta. A liveness da API só verifica a porta TCP e não comprova toda a saúde da aplicação. Como não há Actuator no projeto consultado, não foi inventado um endpoint `/actuator/health`. Em uma evolução, podem ser criados endpoints próprios de saúde.

## Depois de abrir a aplicação: testar a recriação de um Pod

Cadastre e consulte um aluno fictício antes do teste. Em outro terminal:

```powershell
$appPod = kubectl --context docker-desktop -n connect-drive get pods -l app=connect-drive -o jsonpath='{.items[0].metadata.name}'
kubectl --context docker-desktop -n connect-drive delete pod $appPod
kubectl --context docker-desktop -n connect-drive get pods -w
```

O ReplicaSet gerenciado pelo Deployment criará outro Pod para voltar à quantidade desejada. Com uma só réplica haverá uma interrupção enquanto ela é substituída. `Ctrl+C` encerra apenas a observação.

O port-forward é ligado a um Pod específico: quando esse Pod é apagado, execute novamente o comando de port-forward e consulte o aluno. Ele deve continuar no banco separado da aplicação.

## Depois: aumentar as réplicas da aplicação

```powershell
kubectl --context docker-desktop -n connect-drive scale deployment/connect-drive --replicas=2
kubectl --context docker-desktop -n connect-drive rollout status deployment/connect-drive --timeout=300s
kubectl --context docker-desktop -n connect-drive get pods -l app=connect-drive
```

As duas réplicas usam o mesmo PostgreSQL. O Service passa a selecionar os dois Pods prontos. Atualizar o navegador com port-forward não demonstra balanceamento entre réplicas, pois o túnel escolhe um Pod.

O YAML ainda declara `replicas: 1`. Para manter duas réplicas nas próximas aplicações dos arquivos, também altere esse campo em `04-deployment.yaml`. Não aumente as réplicas do StatefulSet PostgreSQL: isso não configura replicação do banco.

## Diagnóstico

Comece pelos comandos abaixo e compartilhe os eventos ou o erro, sem valores de credenciais:

```powershell
kubectl --context docker-desktop -n connect-drive get pods,pvc
kubectl --context docker-desktop -n connect-drive get events --sort-by=.metadata.creationTimestamp
kubectl --context docker-desktop -n connect-drive describe pods -l app=connect-drive
kubectl --context docker-desktop -n connect-drive logs deployment/connect-drive -c connect-drive --tail=80
```

| Situação | Próxima verificação |
|---|---|
| `ErrImageNeverPull` na aplicação | A imagem `connect-drive:1.0` não está disponível no runtime do node. Confira `docker image ls connect-drive`, `docker context show` e se o cluster foi criado com kubeadm. Envie os resultados; ter a imagem no Docker não garante que outro runtime/cluster a possua. |
| `ImagePullBackOff` no PostgreSQL ou init container | Consulte os eventos para identificar falha de acesso ao registro ou download. |
| `Pending` e PVC sem `Bound` | Execute `kubectl --context docker-desktop get storageclass` e descreva o PVC. É necessária uma StorageClass padrão capaz de provisionar o volume. |
| `Init:0/1` por muito tempo | Consulte o Pod `postgres-0` e os logs do container `aguardar-postgres`. |
| `CrashLoopBackOff` na aplicação | Consulte os logs atuais e, se houver reinício, acrescente `--previous` ao comando de logs. Confira conexão, credenciais e migrations. |
| `Running`, mas `READY 0/1` | Consulte os eventos da readiness e os logs. A rota usada na verificação consulta o banco. |
| Porta 8081 ocupada | Use `8082:80` no port-forward e abra `http://localhost:8082`. |

Se usar **kind ou minikube**, a imagem local precisa estar disponível no runtime dos nodes; este pacote não executa uma importação automática. Não troque `Never` por `Always` para tentar resolver uma imagem local inexistente em registro.

Alterar uma senha no Secret não altera a senha já gravada no PostgreSQL de um volume existente. A imagem do banco usa essas variáveis para inicializar um diretório vazio. Mudanças de credenciais exigem uma alteração correspondente no banco. Atualizações de ConfigMap/Secret usadas como variáveis também só chegam aos containers quando eles são recriados.

## Escopo e validação

Foram conferidos sintaxe YAML, referências a ConfigMap/Secret, selectors/labels, portas, nome da imagem, montagem de volume e alinhamento com os arquivos consultados do projeto. A aplicação e os YAMLs não foram executados em um cluster pelo assistente; os comandos acima validam o funcionamento no seu computador. O pacote não altera Java, Dockerfile, Compose ou GitHub e não inclui a imagem Docker.

O laboratório cria um banco de testes e usa credenciais fictícias. Para publicação real, a aplicação também precisa das proteções de acesso e senha ainda pendentes no projeto, além da preparação da infraestrutura.

## Referências

- Projeto: https://github.com/Danieldiaxf/Connect-Drive/tree/development
- Kubernetes no Docker Desktop: https://docs.docker.com/desktop/use-desktop/kubernetes/
- Imagens locais e imagePullPolicy: https://kubernetes.io/docs/concepts/containers/images/
- Volumes persistentes: https://kubernetes.io/docs/concepts/storage/persistent-volumes/
- Probes: https://kubernetes.io/docs/tasks/configure-pod-container/configure-liveness-readiness-startup-probes/
- Imagem oficial do PostgreSQL: https://hub.docker.com/_/postgres
